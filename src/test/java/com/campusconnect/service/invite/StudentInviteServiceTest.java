package com.campusconnect.service.invite;

import com.campusconnect.dto.request.invite.BulkStudentInviteRequest;
import com.campusconnect.dto.request.invite.CompleteInviteSignupRequest;
import com.campusconnect.dto.request.invite.StudentInviteItemRequest;
import com.campusconnect.dto.request.invite.VerifyInviteOtpRequest;
import com.campusconnect.model.AcademicBatch;
import com.campusconnect.model.AcademicClass;
import com.campusconnect.model.StudentInvite;
import com.campusconnect.model.User;
import com.campusconnect.repositories.academic.AcademicBatchRepository;
import com.campusconnect.repositories.academic.AcademicClassRepository;
import com.campusconnect.repositories.auth.StudentInviteRepository;
import com.campusconnect.repositories.user.StudentRepository;
import com.campusconnect.repositories.user.UserRepository;
import com.campusconnect.repositories.user.UserRoleRepository;
import com.campusconnect.service.email.EmailDeliveryException;
import com.campusconnect.service.email.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

class StudentInviteServiceTest {

    private final StudentInviteRepository inviteRepository = mock(StudentInviteRepository.class);
    private final UserRepository userRepository = mock(UserRepository.class);
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final AcademicBatchRepository academicBatchRepository = mock(AcademicBatchRepository.class);
    private final AcademicClassRepository academicClassRepository = mock(AcademicClassRepository.class);
    private final UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final EmailService emailService = mock(EmailService.class);

    private StudentInviteService service;

    @BeforeEach
    void setUp() {
        service = new StudentInviteService(
                inviteRepository,
                userRepository,
                studentRepository,
                academicBatchRepository,
                academicClassRepository,
                userRoleRepository,
                passwordEncoder,
                emailService,
                "https://campusconnect.example"
        );
    }

    @Test
    void returnsIndividualResultsWhenSomeInviteEmailsFail() {
        User inviter = mock(User.class);
        AcademicBatch batch = mock(AcademicBatch.class);
        AcademicClass academicClass = mock(AcademicClass.class);
        when(userRepository.findByEmail("officer@example.com")).thenReturn(Optional.of(inviter));
        when(academicBatchRepository.findById(10L)).thenReturn(Optional.of(batch));
        when(academicClassRepository.findById(1L)).thenReturn(Optional.of(academicClass));
        when(inviteRepository.saveAll(anyList())).thenAnswer(invocation -> {
            List<StudentInvite> invites = invocation.getArgument(0);
            for (int i = 0; i < invites.size(); i++) {
                invites.get(i).setId((long) i + 1);
            }
            return invites;
        });
        doAnswer(invocation -> {
            String email = invocation.getArgument(0);
            if (email.equals("failed@example.com")) {
                throw new EmailDeliveryException("SMTP rejected message", new RuntimeException());
            }
            return null;
        }).when(emailService).sendInviteEmail(anyString(), anyString(), anyString());

        BulkStudentInviteRequest request = new BulkStudentInviteRequest(List.of(
                new StudentInviteItemRequest("sent@example.com", "Sent Student", "S-1", 1L, 10L),
                new StudentInviteItemRequest("failed@example.com", "Failed Student", "S-2", 1L, 10L)
        ));

        var results = service.sendBulkInvites(request, "officer@example.com");

        assertEquals(2, results.size());
        assertEquals("success", results.get(0).status());
        assertEquals("sent@example.com", results.get(0).email());
        assertEquals("failed", results.get(1).status());
        assertEquals("failed@example.com", results.get(1).email());
    }

    @Test
    void resendCanUpdateEmailBeforeSending() {
        StudentInvite invite = StudentInvite.builder()
                .id(12L)
                .email("old@example.com")
                .fullName("Student Name")
                .institutionalId("S-12")
                .inviteTokenHash("old-hash")
                .expiresAt(java.time.Instant.now().plusSeconds(3600))
                .build();
        when(inviteRepository.findById(12L)).thenReturn(Optional.of(invite));

        var result = service.resendInvite(12L, "New.Address@example.com");

        assertEquals("new.address@example.com", result.email());
        assertEquals("success", result.status());
        verify(inviteRepository).save(invite);
        verify(emailService).sendInviteEmail(
                eq("new.address@example.com"),
                eq("Student Name"),
                contains("token=")
        );
    }

    @Test
    void verifiesOtpBeforePasswordSetup() throws Exception {
        StudentInvite invite = StudentInvite.builder()
                .inviteTokenHash("token-hash")
                .otpHash(hash("123456"))
                .otpExpiresAt(java.time.Instant.now().plusSeconds(600))
                .expiresAt(java.time.Instant.now().plusSeconds(3600))
                .build();
        when(inviteRepository.findByInviteTokenHash(anyString())).thenReturn(Optional.of(invite));

        service.verifyOtp(new VerifyInviteOtpRequest("invite-token", "123456"));

        assertTrue(invite.isOtpVerified());
        verify(inviteRepository).save(invite);
    }

    @Test
    void requiresVerifiedOtpBeforeCreatingAccount() {
        StudentInvite invite = StudentInvite.builder()
                .inviteTokenHash("token-hash")
                .expiresAt(java.time.Instant.now().plusSeconds(3600))
                .build();
        when(inviteRepository.findByInviteTokenHash(anyString())).thenReturn(Optional.of(invite));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.completeSignup(new CompleteInviteSignupRequest("invite-token", "password123"))
        );
        verify(userRepository, never()).existsByEmail(anyString());
    }

    private String hash(String value) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(value.getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }
}

package com.campusconnect.service.invite;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.campusconnect.dto.request.invite.BulkStudentInviteRequest;
import com.campusconnect.dto.request.invite.CompleteInviteSignupRequest;
import com.campusconnect.dto.request.invite.SendInviteOtpRequest;
import com.campusconnect.dto.request.invite.StudentInviteItemRequest;
import com.campusconnect.dto.request.invite.VerifyInviteOtpRequest;
import com.campusconnect.dto.response.invite.InviteEmailDeliveryResponse;
import com.campusconnect.dto.response.invite.StudentInviteClassOptionResponse;
import com.campusconnect.dto.response.invite.StudentInviteResponse;
import com.campusconnect.model.AcademicBatch;
import com.campusconnect.model.AcademicClass;
import com.campusconnect.model.Student;
import com.campusconnect.model.StudentInvite;
import com.campusconnect.model.StudentProfileStatus;
import com.campusconnect.model.User;
import com.campusconnect.model.UserRole;
import com.campusconnect.model.UserRoleType;
import com.campusconnect.repositories.academic.AcademicBatchRepository;
import com.campusconnect.repositories.academic.AcademicClassRepository;
import com.campusconnect.repositories.auth.StudentInviteRepository;
import com.campusconnect.repositories.user.StudentRepository;
import com.campusconnect.repositories.user.UserRepository;
import com.campusconnect.repositories.user.UserRoleRepository;
import com.campusconnect.service.email.EmailDeliveryException;
import com.campusconnect.service.email.EmailService;

@Service
public class StudentInviteService {

    private static final Logger LOGGER = LoggerFactory.getLogger(StudentInviteService.class);
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final StudentInviteRepository inviteRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final AcademicBatchRepository academicBatchRepository;
    private final AcademicClassRepository academicClassRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final String frontendUrl;

    public StudentInviteService(
            StudentInviteRepository inviteRepository,
            UserRepository userRepository,
            StudentRepository studentRepository,
            AcademicBatchRepository academicBatchRepository,
            AcademicClassRepository academicClassRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService,
            @Value("${app.frontend-url}") String frontendUrl) {
        this.inviteRepository = inviteRepository;
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.academicBatchRepository = academicBatchRepository;
        this.academicClassRepository = academicClassRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public List<InviteEmailDeliveryResponse> sendBulkInvites(BulkStudentInviteRequest request, String inviterEmail) {
        User inviter = userRepository.findByEmail(inviterEmail)
                .orElseThrow(() -> new IllegalArgumentException("Inviter account not found"));

        Set<String> batchEmails = new HashSet<>();
        Set<String> batchIds = new HashSet<>();
        Map<Long, AcademicClass> classCache = new HashMap<>();
        Map<Long, AcademicBatch> batchCache = new HashMap<>();
        List<StudentInvite> toSave = new ArrayList<>();
        Map<StudentInvite, String> rawTokens = new HashMap<>();

        for (StudentInviteItemRequest item : request.invites()) {
            String email = item.email().trim().toLowerCase();
            String institutionalId = item.institutionalId().trim();

            if (!batchEmails.add(email)) {
                throw new IllegalArgumentException("Duplicate email in request batch: " + email);
            }
            if (!batchIds.add(institutionalId)) {
                throw new IllegalArgumentException("Duplicate institutional ID in request batch: " + institutionalId);
            }
            if (userRepository.existsByEmail(email) || inviteRepository.existsByEmailAndUsedFalse(email)) {
                throw new IllegalArgumentException("Email already registered or invited: " + email);
            }
            if (studentRepository.existsByInstitutionalId(institutionalId)
                    || inviteRepository.existsByInstitutionalIdAndUsedFalse(institutionalId)) {
                throw new IllegalArgumentException("Institutional ID already registered or invited: " + institutionalId);
            }

            AcademicClass academicClass = classCache.computeIfAbsent(item.classId(), id ->
                    academicClassRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Academic class not found: " + id))
            );
            AcademicBatch batch = batchCache.computeIfAbsent(item.batchId(), id ->
                    academicBatchRepository.findById(id)
                            .orElseThrow(() -> new IllegalArgumentException("Academic batch not found: " + id))
            );
            if (academicClass.getBatch() != null
                    && !academicClass.getBatch().getId().equals(batch.getId())) {
                throw new IllegalArgumentException("Academic class does not belong to the selected batch");
            }

            String rawToken = UUID.randomUUID().toString();

            StudentInvite invite = StudentInvite.builder()
                    .email(email)
                    .fullName(item.fullName().trim())
                    .institutionalId(institutionalId)
                    .academicClass(academicClass)
                    .batch(batch)
                    .invitedBy(inviter)
                    .inviteTokenHash(hashToken(rawToken))
                    .expiresAt(Instant.now().plus(48, ChronoUnit.HOURS))
                    .build();

            toSave.add(invite);
            rawTokens.put(invite, rawToken);
        }

        List<StudentInvite> savedInvites = inviteRepository.saveAll(toSave);

        return savedInvites.stream()
                .map(saved -> sendInviteEmail(saved, rawTokens.get(saved)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentInviteResponse> getAllInvites() {
        return inviteRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StudentInviteClassOptionResponse> getClassOptions() {
        List<AcademicBatch> batches = academicBatchRepository.findAllByOrderByStartYearDescNameAsc();
        List<StudentInviteClassOptionResponse> options = new ArrayList<>();
        Set<String> optionKeys = new HashSet<>();
        List<AcademicClass> academicClasses = academicClassRepository.findAll();

        for (AcademicClass academicClass : academicClasses) {
            if (academicClass.getBatch() != null) {
                AcademicBatch batch = academicClass.getBatch();
                if (optionKeys.add(classOptionKey(academicClass, batch.getId()))) {
                    options.add(toClassOption(academicClass, batch));
                }
            }
        }

        for (AcademicClass academicClass : academicClasses) {
            if (academicClass.getBatch() != null) continue;
            for (AcademicBatch batch : batches) {
                if (optionKeys.add(classOptionKey(academicClass, batch.getId()))) {
                    options.add(toClassOption(academicClass, batch));
                }
            }
        }

        options.sort(java.util.Comparator
                .comparing(StudentInviteClassOptionResponse::branch, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(StudentInviteClassOptionResponse::batch, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(StudentInviteClassOptionResponse::section, String.CASE_INSENSITIVE_ORDER));
        return options;
    }

    @Transactional
    public InviteEmailDeliveryResponse resendInvite(Long inviteId, String correctedEmail) {
        StudentInvite invite = inviteRepository.findById(inviteId)
                .orElseThrow(() -> new IllegalArgumentException("Invite not found"));

        if (invite.isUsed()) {
            throw new IllegalArgumentException("Invite has already been used");
        }

        if (correctedEmail != null) {
            String email = correctedEmail.trim().toLowerCase();
            if (userRepository.existsByEmail(email)
                    || inviteRepository.existsByEmailAndUsedFalseAndIdNot(email, inviteId)) {
                throw new IllegalArgumentException("Email already registered or invited: " + email);
            }
            invite.setEmail(email);
        }

        String rawToken = UUID.randomUUID().toString();
        invite.setInviteTokenHash(hashToken(rawToken));
        invite.setOtpHash(null);
        invite.setOtpExpiresAt(null);
        invite.setOtpVerified(false);
        invite.setExpiresAt(Instant.now().plus(48, ChronoUnit.HOURS));

        inviteRepository.save(invite);

        return sendInviteEmail(invite, rawToken);
    }

    @Transactional
    public String sendOtp(SendInviteOtpRequest request) {
        StudentInvite invite = validateActiveInvite(request.token());

        String otp = String.format("%06d", SECURE_RANDOM.nextInt(1_000_000));
        invite.setOtpHash(hashToken(otp));
        invite.setOtpExpiresAt(Instant.now().plus(10, ChronoUnit.MINUTES));
        invite.setOtpVerified(false);

        inviteRepository.save(invite);
        emailService.sendOtpEmail(invite.getEmail(), otp);

        return invite.getEmail();
    }

    @Transactional
    public void verifyOtp(VerifyInviteOtpRequest request) {
        StudentInvite invite = validateActiveInvite(request.token());

        if (invite.getOtpHash() == null || invite.getOtpExpiresAt() == null) {
            throw new IllegalArgumentException("Please request an OTP first");
        }
        if (Instant.now().isAfter(invite.getOtpExpiresAt())) {
            throw new IllegalArgumentException("OTP has expired. Please request a new one");
        }
        if (!invite.getOtpHash().equals(hashToken(request.otp()))) {
            throw new IllegalArgumentException("Invalid OTP");
        }

        invite.setOtpVerified(true);
        inviteRepository.save(invite);
    }

    @Transactional
    public void completeSignup(CompleteInviteSignupRequest request) {
        StudentInvite invite = validateActiveInvite(request.token());

        if (!invite.isOtpVerified() || invite.getOtpHash() == null || invite.getOtpExpiresAt() == null) {
            throw new IllegalArgumentException("Please verify your OTP first");
        }
        if (Instant.now().isAfter(invite.getOtpExpiresAt())) {
            throw new IllegalArgumentException("OTP has expired. Please request a new one");
        }
        if (userRepository.existsByEmail(invite.getEmail())) {
            throw new IllegalArgumentException("Account already exists for this email");
        }

        User user = User.builder()
                .email(invite.getEmail())
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(invite.getFullName())
                .build();
        User savedUser = userRepository.save(user);

        Student student = Student.builder()
                .user(savedUser)
                .academicClass(invite.getAcademicClass())
                .batch(invite.getBatch())
                .fullName(invite.getFullName())
                .institutionalId(invite.getInstitutionalId())
                .profileStatus(StudentProfileStatus.PENDING_COMPLETION)
                .build();
        studentRepository.save(student);

        UserRole studentRole = UserRole.builder()
                .user(savedUser)
                .roleName(UserRoleType.STUDENT)
                .assignedBy(invite.getInvitedBy())
                .build();
        userRoleRepository.save(studentRole);

        invite.setOtpVerified(true);
        invite.setUsed(true);
        invite.setOtpHash(null);
        invite.setOtpExpiresAt(null);
        inviteRepository.save(invite);
    }

    private StudentInvite validateActiveInvite(String rawToken) {
        StudentInvite invite = inviteRepository.findByInviteTokenHash(hashToken(rawToken.trim()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid invite link"));

        if (invite.isUsed()) {
            throw new IllegalArgumentException("This invite link has already been used");
        }
        if (Instant.now().isAfter(invite.getExpiresAt())) {
            throw new IllegalArgumentException("This invite link has expired");
        }
        return invite;
    }

    private StudentInviteResponse toResponse(StudentInvite invite) {
        return new StudentInviteResponse(
                invite.getId(),
                invite.getEmail(),
                invite.getFullName(),
                invite.getInstitutionalId(),
                invite.getAcademicClass().getId(),
                invite.getBatch().getId(),
                invite.isOtpVerified(),
                invite.isUsed(),
                invite.getExpiresAt(),
                invite.getCreatedAt()
        );
    }

    private StudentInviteClassOptionResponse toClassOption(
            AcademicClass academicClass,
            AcademicBatch batch) {
        return new StudentInviteClassOptionResponse(
                academicClass.getId(),
                batch.getId(),
                academicClass.getClassName(),
                batch.getName(),
                academicClass.getSection());
    }

    private String classOptionKey(AcademicClass academicClass, Long batchId) {
        return academicClass.getClassName().toLowerCase(Locale.ROOT)
                + "\u0000" + batchId
                + "\u0000" + academicClass.getSection().toLowerCase(Locale.ROOT);
    }

    private InviteEmailDeliveryResponse sendInviteEmail(StudentInvite invite, String rawToken) {
        String link = frontendUrl + "/signup?token=" + rawToken;
        try {
            emailService.sendInviteEmail(invite.getEmail(), invite.getFullName(), link);
            return new InviteEmailDeliveryResponse(
                    invite.getId(),
                    invite.getEmail(),
                    "success",
                    "Email accepted by the SMTP server; inbox delivery is not guaranteed."
            );
        } catch (EmailDeliveryException e) {
            LOGGER.warn("Invite email delivery failed for invite {}", invite.getId(), e);
            return new InviteEmailDeliveryResponse(
                    invite.getId(),
                    invite.getEmail(),
                    "failed",
                    "Email delivery failed. Check the recipient address or mail settings, then retry."
            );
        }
    }

    private String hashToken(String raw) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }
}
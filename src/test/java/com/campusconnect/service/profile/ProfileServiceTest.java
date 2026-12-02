package com.campusconnect.service.profile;

import com.campusconnect.dto.request.profile.OfficerDetailsRequest;
import com.campusconnect.dto.request.profile.StudentDetailsRequest;
import com.campusconnect.model.Officer;
import com.campusconnect.model.Student;
import com.campusconnect.model.StudentProfileStatus;
import com.campusconnect.model.User;
import com.campusconnect.repositories.user.OfficerRepository;
import com.campusconnect.repositories.user.StudentRepository;
import com.campusconnect.repositories.user.UserRepository;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProfileServiceTest {
    private final UserRepository userRepository = mock(UserRepository.class);
    private final StudentRepository studentRepository = mock(StudentRepository.class);
    private final OfficerRepository officerRepository = mock(OfficerRepository.class);
    private final ProfileService profileService =
            new ProfileService(userRepository, studentRepository, officerRepository);

    @Test
    void submittingStudentDetailsMarksProfileCompleteAndSavesLinks() {
        User user = User.builder().id(4L).email("student@example.com").build();
        Student student = Student.builder()
                .userId(4L)
                .user(user)
                .fullName("Student Name")
                .institutionalId("S-4")
                .build();
        when(userRepository.findByEmail("student@example.com")).thenReturn(Optional.of(user));
        when(studentRepository.findById(4L)).thenReturn(Optional.of(student));

        profileService.submitStudentDetails(
                "student@example.com",
                new StudentDetailsRequest("1234567890", "https://resume.example", null, "https://github.com/student"));

        assertEquals(StudentProfileStatus.COMPLETED, student.getProfileStatus());
        assertEquals("https://resume.example", student.getResumeUrl());
        assertEquals("https://github.com/student", student.getGithubUrl());
        verify(studentRepository).save(student);
    }

    @Test
    void submittingOfficerDetailsMarksProfileComplete() {
        User user = User.builder().id(8L).email("officer@example.com").build();
        Officer officer = Officer.builder()
                .userId(8L)
                .user(user)
                .fullName("Officer Name")
                .institutionalId("O-8")
                .build();
        when(userRepository.findByEmail("officer@example.com")).thenReturn(Optional.of(user));
        when(officerRepository.findById(8L)).thenReturn(Optional.of(officer));

        profileService.submitOfficerDetails(
                "officer@example.com",
                new OfficerDetailsRequest("1234567890", "Career Services", "Placement Officer"));

        assertTrue(officer.isDetailsSubmitted());
        assertEquals("Career Services", officer.getDepartment());
        assertEquals("Placement Officer", officer.getDesignation());
        verify(officerRepository).save(officer);
    }
}

package com.campusconnect.service.profile;

import java.util.List;

import org.springframework.stereotype.Service;

import com.campusconnect.dto.request.profile.OfficerDetailsRequest;
import com.campusconnect.dto.request.profile.ProfileUpdateRequest;
import com.campusconnect.dto.request.profile.StudentDetailsRequest;
import com.campusconnect.dto.response.profile.ProfilePageResponse;
import com.campusconnect.model.Officer;
import com.campusconnect.model.Student;
import com.campusconnect.model.StudentProfileStatus;
import com.campusconnect.model.User;
import com.campusconnect.repositories.user.OfficerRepository;
import com.campusconnect.repositories.user.StudentRepository;
import com.campusconnect.repositories.user.UserRepository;

import jakarta.transaction.Transactional;

@Service
public class ProfileService {
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final OfficerRepository officerRepository;

    public ProfileService(
            UserRepository userRepository,
            StudentRepository studentRepository,
            OfficerRepository officerRepository) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.officerRepository = officerRepository;
    }

    @Transactional
    public ProfilePageResponse getProfile(String email) {
        User user = findUser(email);
        Student student = studentRepository.findById(user.getId()).orElse(null);
        Officer officer = officerRepository.findById(user.getId()).orElse(null);

        return new ProfilePageResponse(
                firstNonBlank(user.getFullName(), student == null ? null : student.getFullName(),
                        officer == null ? null : officer.getFullName()),
                user.getEmail(),
                firstNonBlank(user.getPhoneNumber(), student == null ? null : student.getPhoneNumber(),
                        officer == null ? null : officer.getPhoneNumber()),
                firstNonBlank(user.getDepartment(), officer == null ? null : officer.getDepartment()),
                firstNonBlank(user.getDesignation(), officer == null ? null : officer.getDesignation()),
                user.getProfilePictureUrl(),
                student == null ? null : student.getResumeName(),
                student == null ? null : student.getResumeUrl(),
                student == null ? null : student.getLinkedinUrl(),
                student == null ? null : student.getGithubUrl(),
                List.of()
        );
    }

    @Transactional
    public ProfilePageResponse updateProfile(String email, ProfileUpdateRequest request) {
        User user = findUser(email);
        Student student = studentRepository.findById(user.getId()).orElse(null);
        Officer officer = officerRepository.findById(user.getId()).orElse(null);

        user.setFullName(request.name().trim());
        user.setPhoneNumber(request.phoneNumber().trim());
        user.setDepartment(request.department().trim());
        user.setDesignation(optionalValue(request.designation()));
        user.setProfilePictureUrl(optionalValue(request.profilePictureUrl()));
        user.setDetailsSubmitted(true);

        if (student != null) {
            student.setFullName(request.name().trim());
            student.setPhoneNumber(request.phoneNumber().trim());
            student.setResumeUrl(optionalValue(request.resumeUrl()));
            student.setLinkedinUrl(optionalValue(request.linkedinUrl()));
            student.setGithubUrl(optionalValue(request.githubUrl()));
            student.setProfileStatus(StudentProfileStatus.COMPLETED);
            studentRepository.save(student);
        }

        if (officer != null) {
            officer.setFullName(request.name().trim());
            officer.setPhoneNumber(request.phoneNumber().trim());
            officer.setDepartment(request.department().trim());
            officer.setDesignation(optionalValue(request.designation()));
            officer.setDetailsSubmitted(true);
            officerRepository.save(officer);
        }

        userRepository.save(user);
        return getProfile(email);
    }

    @Transactional
    public void submitStudentDetails(String email, StudentDetailsRequest request) {
        User user = findUser(email);
        Student student = studentRepository.findById(user.getId())
                .orElseThrow(() -> new IllegalArgumentException("Student profile was not found"));

        student.setPhoneNumber(request.phoneNumber().trim());
        user.setPhoneNumber(request.phoneNumber().trim());
        if (request.department() != null && !request.department().isBlank()) {
            user.setDepartment(request.department().trim());
        }
        user.setDetailsSubmitted(true);
        student.setResumeUrl(optionalValue(request.resumeUrl()));
        student.setLinkedinUrl(optionalValue(request.linkedinUrl()));
        student.setGithubUrl(optionalValue(request.githubUrl()));
        student.setProfileStatus(StudentProfileStatus.COMPLETED);
        studentRepository.save(student);
        userRepository.save(user);
    }

    @Transactional
    public void submitOfficerDetails(String email, OfficerDetailsRequest request) {
        User user = findUser(email);
        user.setPhoneNumber(request.phoneNumber().trim());
        user.setDepartment(request.department().trim());
        user.setDesignation(optionalValue(request.designation()));
        user.setDetailsSubmitted(true);
        userRepository.save(user);

        officerRepository.findById(user.getId()).ifPresent(officer -> {
            officer.setPhoneNumber(request.phoneNumber().trim());
            officer.setDepartment(request.department().trim());
            officer.setDesignation(optionalValue(request.designation()));
            officer.setDetailsSubmitted(true);
            officerRepository.save(officer);
        });
    }

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Account was not found"));
    }

    private String optionalValue(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return null;
    }
}

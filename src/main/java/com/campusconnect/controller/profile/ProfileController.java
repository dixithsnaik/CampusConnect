package com.campusconnect.controller.profile;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campusconnect.dto.request.profile.OfficerDetailsRequest;
import com.campusconnect.dto.request.profile.ProfileUpdateRequest;
import com.campusconnect.dto.request.profile.StudentDetailsRequest;
import com.campusconnect.dto.response.profile.ProfileCompletionResponse;
import com.campusconnect.dto.response.profile.ProfilePageResponse;
import com.campusconnect.security.AuthCookieManager;
import com.campusconnect.service.profile.ProfileService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("${api.prefix}/profile")
public class ProfileController {
    private final ProfileService profileService;
    private final AuthCookieManager authCookieManager;

    public ProfileController(ProfileService profileService, AuthCookieManager authCookieManager) {
        this.profileService = profileService;
        this.authCookieManager = authCookieManager;
    }

    @GetMapping("/me")
    public ProfilePageResponse getProfile(Authentication authentication) {
        return profileService.getProfile(authentication.getName());
    }

    @PutMapping("/me")
    public ResponseEntity<ProfilePageResponse> updateProfile(
            @Valid @RequestBody ProfileUpdateRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest) {
        ProfilePageResponse updatedProfile = profileService.updateProfile(authentication.getName(), request);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        authCookieManager.createDetailsSubmittedCookie(true, servletRequest.isSecure()).toString())
                .body(updatedProfile);
    }

    @PutMapping("/student/details")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ProfileCompletionResponse> submitStudentDetails(
            @Valid @RequestBody StudentDetailsRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest) {
        profileService.submitStudentDetails(authentication.getName(), request);
        return detailsSubmittedResponse(servletRequest);
    }

    @PutMapping("/officer/details")
    @PreAuthorize("hasAnyRole('OFFICER', 'PS', 'APS', 'PO', 'ADMIN')")
    public ResponseEntity<ProfileCompletionResponse> submitOfficerDetails(
            @Valid @RequestBody OfficerDetailsRequest request,
            Authentication authentication,
            HttpServletRequest servletRequest) {
        profileService.submitOfficerDetails(authentication.getName(), request);
        return detailsSubmittedResponse(servletRequest);
    }

    private ResponseEntity<ProfileCompletionResponse> detailsSubmittedResponse(HttpServletRequest servletRequest) {
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        authCookieManager.createDetailsSubmittedCookie(true, servletRequest.isSecure()).toString())
                .body(new ProfileCompletionResponse(true));
    }
}

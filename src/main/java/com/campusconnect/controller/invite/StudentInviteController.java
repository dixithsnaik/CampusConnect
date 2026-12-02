package com.campusconnect.controller.invite;

import com.campusconnect.dto.request.invite.BulkStudentInviteRequest;
import com.campusconnect.dto.request.invite.CompleteInviteSignupRequest;
import com.campusconnect.dto.request.invite.ResendStudentInviteRequest;
import com.campusconnect.dto.request.invite.SendInviteOtpRequest;
import com.campusconnect.dto.request.invite.VerifyInviteOtpRequest;
import com.campusconnect.dto.response.invite.InviteEmailDeliveryResponse;
import com.campusconnect.dto.response.invite.StudentInviteClassOptionResponse;
import com.campusconnect.dto.response.invite.StudentInviteResponse;
import com.campusconnect.service.invite.StudentInviteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${api.prefix}/auth")
public class StudentInviteController {

    private final StudentInviteService inviteService;

    public StudentInviteController(StudentInviteService inviteService) {
        this.inviteService = inviteService;
    }

    @PostMapping("/invites/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER', 'PO')")
    public ResponseEntity<List<InviteEmailDeliveryResponse>> sendBulkInvites(
            @Valid @RequestBody BulkStudentInviteRequest request,
            Authentication authentication) {
        List<InviteEmailDeliveryResponse> results =
                inviteService.sendBulkInvites(request, authentication.getName());
        long successCount = results.stream().filter(result -> result.status().equals("success")).count();
        HttpStatus status = successCount == results.size()
                ? HttpStatus.CREATED
                : successCount == 0 ? HttpStatus.BAD_GATEWAY : HttpStatus.MULTI_STATUS;
        return ResponseEntity.status(status).body(results);
    }

    @GetMapping("/invites/students")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER', 'PS', 'APS', 'PO')")
    public ResponseEntity<List<StudentInviteResponse>> getInvites() {
        return ResponseEntity.ok(inviteService.getAllInvites());
    }

    @GetMapping("/invites/students/options")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER', 'PO')")
    public ResponseEntity<List<StudentInviteClassOptionResponse>> getStudentInviteOptions() {
        return ResponseEntity.ok(inviteService.getClassOptions());
    }

    @PostMapping("/invite/students/{id}/resend")
    @PreAuthorize("hasAnyRole('ADMIN', 'OFFICER', 'PO')")
    public ResponseEntity<InviteEmailDeliveryResponse> resendInvite(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) ResendStudentInviteRequest request) {
        InviteEmailDeliveryResponse result =
                inviteService.resendInvite(id, request == null ? null : request.email());
        HttpStatus status = result.status().equals("success") ? HttpStatus.OK : HttpStatus.BAD_GATEWAY;
        return ResponseEntity.status(status).body(result);
    }
    
    @PostMapping("/invites/send-otp")
    public ResponseEntity<Map<String,String>> sendOtp(@Valid @RequestBody SendInviteOtpRequest request) {
        String email = inviteService.sendOtp(request);
        return ResponseEntity.ok(Map.of(
                "message", "OTP sent to " + email,
                "email", email
        ));
    }

    @PostMapping("/invites/verify-otp")
    public ResponseEntity<Void> verifyOtp(@Valid @RequestBody VerifyInviteOtpRequest request) {
        inviteService.verifyOtp(request);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/invites/complete-signup")
    public ResponseEntity<Void> completeSignup(@Valid @RequestBody CompleteInviteSignupRequest request) {
        inviteService.completeSignup(request);
        return ResponseEntity.noContent().build();
    }
}
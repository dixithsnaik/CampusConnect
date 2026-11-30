package com.campusconnect.dto.response.invite;

public record InviteEmailDeliveryResponse(
        Long inviteId,
        String email,
        String status,
        String message
) {}

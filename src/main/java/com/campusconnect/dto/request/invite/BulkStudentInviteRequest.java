package com.campusconnect.dto.request.invite;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record BulkStudentInviteRequest(
        @NotEmpty(message = "At least one student invite is required")
        List<@Valid StudentInviteItemRequest> invites
) {}
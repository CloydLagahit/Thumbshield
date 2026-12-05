package com.csit321g5.thumbshield.lagahit.login;

import com.csit321g5.thumbshield.common.dto.UserSummary;
import java.time.LocalDateTime;

public record LoginResponse(String token, String tokenType, LocalDateTime expiresAt, UserSummary user) {
}

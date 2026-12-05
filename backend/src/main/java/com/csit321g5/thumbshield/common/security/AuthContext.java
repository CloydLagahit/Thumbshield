package com.csit321g5.thumbshield.common.security;

import com.csit321g5.thumbshield.common.entity.UserRole;

/** Who is calling: filled in by AuthInterceptor after the token is checked. */
public record AuthContext(Long userId, UserRole role, Long sessionId) {
}

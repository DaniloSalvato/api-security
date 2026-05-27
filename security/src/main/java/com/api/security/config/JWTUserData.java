package com.api.security.config;

import lombok.Builder;

@Builder
public record JWTUserData(Long id, String email) {
}

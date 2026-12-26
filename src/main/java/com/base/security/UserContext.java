package com.base.security;

import com.base.exception.BadRequestException;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UserContext {
    private final CurrentUserProvider users;

    public UserContext(CurrentUserProvider users) { this.users = users; }

    public UUID userId() {
        try {
            return UUID.fromString(users.requireUserId());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            throw new BadRequestException("Authenticated user identity must be a UUID");
        }
    }
}

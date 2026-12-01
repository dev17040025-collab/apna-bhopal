package com.apnabhopal.api;

import com.apnabhopal.entity.AppUser;
import com.apnabhopal.entity.Role;
import com.apnabhopal.repository.AppUserRepository;
import com.apnabhopal.security.JwtService;

/** Small helper: creates a user (if needed) and returns "Bearer <jwt>" for it. */
final class TestUsers {

    private TestUsers() {
    }

    static String bearer(AppUserRepository users, JwtService jwt, String mobile, Role role) {
        AppUser u = users.findByMobile(mobile)
                .orElseGet(() -> users.save(AppUser.builder().mobile(mobile).name("Test " + role).role(role).build()));
        return "Bearer " + jwt.generate(u);
    }
}

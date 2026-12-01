package com.apnabhopal.controller;

import com.apnabhopal.dto.UserResponse;
import com.apnabhopal.entity.AppUser;
import com.apnabhopal.entity.Role;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.repository.AppUserRepository;
import com.apnabhopal.service.LoginId;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/** Admin: add / remove other admins. Each admin logs in with OTP (email or mobile). */
@RestController
@RequestMapping("/api/admin/admins")
@RequiredArgsConstructor
public class AdminUserController {

    private final AppUserRepository userRepository;

    @GetMapping
    public List<UserResponse> list() {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.ADMIN)
                .map(this::toResponse)
                .toList();
    }

    /** Body: {"name": "...", "email": "..."} or {"name": "...", "mobile": "..."} */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse add(@RequestBody Map<String, String> body) {
        LoginId id = LoginId.of(body.get("mobile"), body.get("email"));
        String name = body.get("name") == null ? null : body.get("name").trim();
        if (name != null && name.length() > 80) {
            name = name.substring(0, 80);
        }
        AppUser u = (id.isEmail() ? userRepository.findByEmailIgnoreCase(id.value()) : userRepository.findByMobile(id.value()))
                .orElse(null);
        if (u == null) {
            AppUser.AppUserBuilder b = AppUser.builder().name(name == null || name.isBlank() ? "Admin" : name).role(Role.ADMIN);
            u = id.isEmail() ? b.email(id.value()).build() : b.mobile(id.value()).build();
        } else {
            u.setRole(Role.ADMIN);
            u.setActive(true);
            if (name != null && !name.isBlank()) {
                u.setName(name);
            }
        }
        return toResponse(userRepository.save(u));
    }

    @DeleteMapping("/{id}")
    public Map<String, String> remove(@AuthenticationPrincipal Long myId, @PathVariable Long id) {
        if (id.equals(myId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Aap khud ko admin se nahi hata sakte");
        }
        AppUser u = userRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User nahi mila"));
        if (u.getRole() != Role.ADMIN) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ye admin nahi hai");
        }
        u.setRole(Role.CLIENT);
        userRepository.save(u);
        return Map.of("message", "Admin hata diya gaya");
    }

    private UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getId(), u.getName(), u.getMobile(), u.getEmail(), u.getRole().name());
    }
}

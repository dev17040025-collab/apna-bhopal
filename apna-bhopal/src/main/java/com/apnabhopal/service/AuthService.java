package com.apnabhopal.service;

import com.apnabhopal.dto.AuthResponse;
import com.apnabhopal.dto.FirebaseLoginRequest;
import com.apnabhopal.dto.SendOtpRequest;
import com.apnabhopal.dto.UserResponse;
import com.apnabhopal.dto.VerifyOtpRequest;
import com.apnabhopal.entity.AppUser;
import com.apnabhopal.entity.OtpChannel;
import com.apnabhopal.entity.Role;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.repository.AppUserRepository;
import com.apnabhopal.security.JwtService;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/** Login with email OTP (free) or mobile OTP. Customer, Owner and Admin portals stay strictly separate. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final OtpService otpService;
    private final AppUserRepository userRepository;
    private final JwtService jwtService;
    private final FirebaseTokenService firebase;

    /** role = which login page: CLIENT / OWNER / ADMIN (empty = CLIENT). Portal is checked BEFORE any OTP is sent. */
    public void sendOtp(SendOtpRequest req, String clientIp) {
        LoginId id = LoginId.of(req.mobile(), req.email());
        checkPortal(portal(req.role()), findUser(id));
        otpService.send(id, clientIp);
    }

    /** Only checks whether this email/number may use this login page (no OTP is sent). */
    public void checkLogin(SendOtpRequest req) {
        LoginId id = LoginId.of(req.mobile(), req.email());
        checkPortal(portal(req.role()), findUser(id));
    }

    /** Optional: Firebase phone login (only when app.firebase.enabled=true). */
    public AuthResponse firebaseLogin(FirebaseLoginRequest req) {
        String mobile = firebase.verifyAndGetMobile(req.idToken());
        return finishLogin(new LoginId(OtpChannel.SMS, mobile), portal(req.role()), req.name());
    }

    public AuthResponse verifyOtp(VerifyOtpRequest req) {
        LoginId id = LoginId.of(req.mobile(), req.email());
        Role portal = portal(req.role());
        checkPortal(portal, findUser(id)); // role first, then OTP
        otpService.verify(id, req.otp());
        return finishLogin(id, portal, req.name());
    }

    public UserResponse me(Long userId) {
        AppUser user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "User nahi mila"));
        return toResponse(user);
    }

    private AuthResponse finishLogin(LoginId id, Role portal, String nameIn) {
        checkPortal(portal, findUser(id));
        AppUser user = findUser(id).orElseGet(() -> createUser(id, nameIn, portal));
        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Ye account band hai");
        }
        // A customer can later become an owner. Nobody becomes ADMIN this way.
        if (user.getRole() == Role.CLIENT && portal == Role.OWNER) {
            user.setRole(Role.OWNER);
            userRepository.save(user);
        }
        return new AuthResponse(jwtService.generate(user), toResponse(user));
    }

    private Optional<AppUser> findUser(LoginId id) {
        return id.isEmail() ? userRepository.findByEmailIgnoreCase(id.value()) : userRepository.findByMobile(id.value());
    }

    private Role portal(String role) {
        if (role == null || role.isBlank()) {
            return Role.CLIENT;
        }
        try {
            return Role.valueOf(role.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Galat login type");
        }
    }

    private void checkPortal(Role portal, Optional<AppUser> found) {
        if (found.isEmpty()) {
            if (portal == Role.ADMIN) {
                throw new ApiException(HttpStatus.FORBIDDEN, "Ye admin account nahi hai");
            }
            return; // new customer/owner will be created
        }
        Role actual = found.get().getRole();
        if (portal == Role.ADMIN && actual != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Ye admin account nahi hai");
        }
        if (actual == Role.ADMIN && portal != Role.ADMIN) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Ye admin account hai, Admin login page se login karein");
        }
        if (actual == Role.OWNER && portal == Role.CLIENT) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Ye Owner account hai, Owner login se login karein");
        }
    }

    private AppUser createUser(LoginId id, String nameIn, Role portal) {
        String name = nameIn == null ? null : nameIn.trim();
        if (name != null && name.length() > 80) {
            name = name.substring(0, 80);
        }
        AppUser.AppUserBuilder b = AppUser.builder()
                .name(name)
                .role(portal == Role.OWNER ? Role.OWNER : Role.CLIENT);
        if (id.isEmail()) {
            b.email(id.value());
        } else {
            b.mobile(id.value());
        }
        return userRepository.save(b.build());
    }

    private UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getId(), u.getName(), u.getMobile(), u.getEmail(), u.getRole().name());
    }
}

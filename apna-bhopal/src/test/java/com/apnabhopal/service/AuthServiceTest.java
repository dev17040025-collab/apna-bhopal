package com.apnabhopal.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.apnabhopal.dto.SendOtpRequest;
import com.apnabhopal.entity.AppUser;
import com.apnabhopal.entity.Role;
import com.apnabhopal.exception.ApiException;
import com.apnabhopal.repository.AppUserRepository;
import com.apnabhopal.security.JwtService;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/**
 * Unit tests for portal eligibility and OTP dispatch at the authentication-service boundary.
 *
 * <p>Each test uses Mockito in place of persistence and downstream services. This keeps the
 * scenarios deterministic and makes side effects observable: repository lookups are stubbed
 * with the account/absence needed by the scenario, while OTP calls are verified where relevant.
 * The tests follow Arrange-Act-Assert and distinguish the portal-only {@code checkLogin} path
 * from {@code sendOtp}, which dispatches an OTP only after portal eligibility succeeds.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    /** Mock OTP sender, used to prove an eligible login proceeds and a forbidden one does not. */
    @Mock
    private OtpService otpService;

    /** Mock user lookup so tests can model either an absent account or a specific account role. */
    @Mock
    private AppUserRepository userRepository;

    /** Required constructor collaborator; JWT behavior is outside the portal checks tested here. */
    @Mock
    private JwtService jwtService;

    /** Required constructor collaborator; Firebase authentication is not exercised by these cases. */
    @Mock
    private FirebaseTokenService firebase;

    /** Creates the service and injects all mocks without starting the Spring container. */
    @InjectMocks
    private AuthService service;

    /**
     * Verifies that an unknown email cannot enter the admin login flow.
     *
     * <p>Arrange: configure the repository to report no account for the requested email. Act:
     * submit that email for the ADMIN portal through {@code sendOtp}. Assert: the service returns
     * HTTP 403 and never invokes the OTP sender. The negative interaction check is important:
     * rejecting the request after sending a code would still create an unwanted side effect.
     */
    @Test
    void refusesAdminPortalForUnknownEmailWithoutSendingOtp() {
        given(userRepository.findByEmailIgnoreCase("new@example.com")).willReturn(Optional.empty());

        ApiException error = assertThrows(ApiException.class,
                () -> service.sendOtp(new SendOtpRequest(null, "new@example.com", "ADMIN"), "127.0.0.1"));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatus());
        verify(otpService, never()).send(
                org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any());
    }

    /**
     * Verifies that an existing account cannot use a different role's portal.
     *
     * <p>Arrange: return an active OWNER account for the requested email. Act: ask the
     * portal-only {@code checkLogin} operation to validate it as CLIENT. Assert: the service
     * raises HTTP 403 and provides a message directing the user to the owner login page.
     * This checks both the authorization decision and the user-facing explanation.
     */
    @Test
    void refusesOwnerAccountOnClientPortal() {
        AppUser owner = AppUser.builder().id(4L).name("Asha").email("owner@example.com")
                .role(Role.OWNER).active(true).build();
        given(userRepository.findByEmailIgnoreCase("owner@example.com")).willReturn(Optional.of(owner));

        ApiException error = assertThrows(ApiException.class,
                () -> service.checkLogin(new SendOtpRequest(null, "owner@example.com", "CLIENT")));

        assertEquals(HttpStatus.FORBIDDEN, error.getStatus());
        assertEquals("Ye Owner account hai, Owner login se login karein", error.getMessage());
    }

    /**
     * Verifies the successful path when the account role matches the requested portal.
     *
     * <p>Arrange: return an existing CLIENT account for the email. Act: request an OTP for the
     * CLIENT portal. Assert: no portal exception is raised and the OTP service receives an
     * email-channel {@link LoginId} plus the original client IP. Verifying the exact arguments
     * documents the boundary between authentication checks and OTP delivery.
     */
    @Test
    void allowsMatchingExistingPortalAndOnlyThenSendsOtp() {
        AppUser customer = AppUser.builder().id(4L).name("Ravi").email("ravi@example.com")
                .role(Role.CLIENT).active(true).build();
        given(userRepository.findByEmailIgnoreCase("ravi@example.com")).willReturn(Optional.of(customer));

        service.sendOtp(new SendOtpRequest(null, "ravi@example.com", "CLIENT"), "127.0.0.1");

        verify(otpService).send(new LoginId(com.apnabhopal.entity.OtpChannel.EMAIL, "ravi@example.com"), "127.0.0.1");
    }
}

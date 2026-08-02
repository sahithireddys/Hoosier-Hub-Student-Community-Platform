package p566.hoosierhub.server.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.security.JwtTokenUtil;
import p566.hoosierhub.server.service.auth.UserService;
import p566.hoosierhub.server.service.auth.UserValidationException;

public class AuthControllerTest {

  @Mock private UserService userService;
  @Mock private JwtTokenUtil jwtTokenUtil;

  @InjectMocks private AuthController authController;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void register_createsUserSuccessfully() throws UserValidationException {
    User user = new User();
    when(userService.registerUser(any(User.class)))
        .thenReturn(Map.of("id", "userId", "message", "User registered successfully"));

    ResponseEntity<?> response = authController.register(user);

    assertEquals(HttpStatus.CREATED, response.getStatusCode());
  }

  @Test
  void register_failsUserValidation() throws UserValidationException {
    User user = new User();
    doThrow(new UserValidationException("Validation failed"))
        .when(userService)
        .registerUser(any(User.class));

    ResponseEntity<?> response = authController.register(user);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals(
        "User validation failed: Validation failed", ((Map<?, ?>) response.getBody()).get("error"));
  }

  @Test
  void logout_successful() throws UserValidationException {
    when(jwtTokenUtil.validateToken("Bearer valid-token")).thenReturn(true);

    ResponseEntity<?> response = authController.logout("Bearer valid-token");

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("Logout successful", ((Map<?, ?>) response.getBody()).get("message"));
  }

  @Test
  void logout_invalidToken() throws UserValidationException {
    doThrow(new UserValidationException("Invalid token")).when(userService).logout("invalid-token");

    ResponseEntity<?> response = authController.logout("Bearer invalid-token");

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    assertEquals("Invalid token", ((Map<?, ?>) response.getBody()).get("error"));
  }

  @Test
  void forgotPassword_successful() {
    Map<String, String> payload = Map.of("email", "user@example.com");

    ResponseEntity<?> response = authController.forgotPassword(payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("Password reset email sent", ((Map<?, ?>) response.getBody()).get("message"));
  }

  @Test
  void forgotPassword_missingEmail() {
    Map<String, String> payload = Map.of();

    ResponseEntity<?> response = authController.forgotPassword(payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("Email is required", ((Map<?, ?>) response.getBody()).get("error"));
  }

  @Test
  void forgotPassword_invalidEmail() throws UserValidationException {
    Map<String, String> payload = Map.of("email", "user@example.com");
    doThrow(new UserValidationException("Invalid email"))
        .when(userService)
        .initiatePasswordReset("user@example.com");

    ResponseEntity<?> response = authController.forgotPassword(payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("Invalid email", ((Map<?, ?>) response.getBody()).get("error"));
  }

  @Test
  void resetPassword_successful() {
    Map<String, String> payload = Map.of("resetToken", "token", "newPassword", "newPass");

    ResponseEntity<?> response = authController.resetPassword(payload);

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals(
        "Password has been reset successfully!", ((Map<?, ?>) response.getBody()).get("message"));
  }

  @Test
  void resetPassword_missingResetToken() {
    Map<String, String> payload = Map.of("newPassword", "newPass");

    ResponseEntity<?> response = authController.resetPassword(payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("Reset token is required", ((Map<?, ?>) response.getBody()).get("error"));
  }

  @Test
  void resetPassword_missingNewPassword() {
    Map<String, String> payload = Map.of("resetToken", "token");

    ResponseEntity<?> response = authController.resetPassword(payload);

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals("New password is required", ((Map<?, ?>) response.getBody()).get("error"));
  }

  @Test
  void resetPassword_invalidToken() throws UserValidationException {
    Map<String, String> payload = Map.of("resetToken", "token", "newPassword", "newPass");
    doThrow(new UserValidationException("Invalid token"))
        .when(userService)
        .verifyResetTokenAndResetPassword("token", "newPass");

    ResponseEntity<?> response = authController.resetPassword(payload);

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    assertEquals(
        "User validation failed: Invalid token", ((Map<?, ?>) response.getBody()).get("error"));
  }

  @Test
  void refreshToken_successful() throws UserValidationException {
    when(userService.refreshToken("token")).thenReturn("newToken");

    ResponseEntity<?> response = authController.refreshToken("Bearer token");

    assertEquals(HttpStatus.OK, response.getStatusCode());
    assertEquals("newToken", ((Map<?, ?>) response.getBody()).get("token"));
  }

  @Test
  void refreshToken_invalidToken() throws UserValidationException {
    doThrow(new UserValidationException("Invalid token")).when(userService).refreshToken("token");

    ResponseEntity<?> response = authController.refreshToken("Bearer token");

    assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
    assertEquals(
        "Invalid token", ((Map<?, ?>) Objects.requireNonNull(response.getBody())).get("error"));
  }

  @Test
  void refreshToken_noBearerToken() throws UserValidationException {
    doThrow(new UserValidationException("Invalid token")).when(userService).refreshToken("token");

    ResponseEntity<?> response = authController.refreshToken("token");

    assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    assertEquals(
        "Invalid token format",
        ((Map<?, ?>) Objects.requireNonNull(response.getBody())).get("error"));
  }
}

package p566.hoosierhub.server.controller;

import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.service.auth.UserService;
import p566.hoosierhub.server.service.auth.UserValidationException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
  private final UserService userService;

  @Autowired
  public AuthController(UserService userService) {
    this.userService = userService;
  }

  private static ResponseEntity<Map<String, String>> validateBearerToken(String token) {
    if (token == null || token.isEmpty()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "Token is required"));
    }
    if (!token.startsWith("Bearer ")) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "Invalid token format"));
    }
    return null;
  }

  private static String stripTokenFromBearer(String token) {
    token = token.substring(7);
    return token;
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@Valid @RequestBody User user) {
    try {
      return ResponseEntity.status(HttpStatus.CREATED).body(userService.registerUser(user));
    } catch (UserValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "User validation failed: " + e.getMessage()));
    }
  }

  @PostMapping("/logout")
  public ResponseEntity<?> logout(@RequestHeader("Authorization") String token) {
    try {
      ResponseEntity<Map<String, String>> BAD_REQUEST = validateBearerToken(token);
      if (BAD_REQUEST != null) return BAD_REQUEST;
      token = stripTokenFromBearer(token);
      userService.logout(token);
      return ResponseEntity.ok(Map.of("message", "Logout " + "successful"));
    } catch (UserValidationException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid token"));
    }
  }

  @PostMapping("/forgot-password")
  public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> payload) {
    String email = payload.get("email");
    if (email == null || email.isEmpty()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "Email is required"));
    }
    try {
      userService.initiatePasswordReset(email);
      return ResponseEntity.ok(Map.of("message", "Password reset email sent"));
    } catch (UserValidationException e) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
    }
  }

  @PostMapping("/reset-password")
  public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> payload) {
    String resetToken = payload.get("resetToken");
    String newPassword = payload.get("newPassword");

    if (resetToken == null || resetToken.isEmpty()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "Reset token is required"));
    }
    if (newPassword == null || newPassword.isEmpty()) {
      return ResponseEntity.status(HttpStatus.BAD_REQUEST)
          .body(Map.of("error", "New password is required"));
    }
    try {
      userService.verifyResetTokenAndResetPassword(resetToken, newPassword);
      return ResponseEntity.ok(Map.of("message", "Password has been reset successfully!"));
    } catch (UserValidationException e) {
      if (e.getMessage().contains("not found")) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("error", "Reset request not found"));
      }
      if (e.getMessage().contains("is required")) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", e.getMessage()));
      }
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "User validation failed: " + e.getMessage()));
    }
  }

  @PostMapping("/refresh-token")
  public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String token) {
    try {
      ResponseEntity<Map<String, String>> BAD_REQUEST = validateBearerToken(token);
      if (BAD_REQUEST != null) return BAD_REQUEST;
      token = stripTokenFromBearer(token);
      String newToken = userService.refreshToken(token);
      return ResponseEntity.ok(Map.of("token", newToken));
    } catch (UserValidationException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
    }
  }
}

package p566.hoosierhub.server.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import p566.hoosierhub.server.model.Profile;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.repository.UserRepository;
import p566.hoosierhub.server.security.JwtTokenUtil;
import p566.hoosierhub.server.security.NetworkConfigConstants;
import p566.hoosierhub.server.service.auth.EmailService;
import p566.hoosierhub.server.service.auth.UserService;
import p566.hoosierhub.server.service.auth.UserValidationException;
import p566.hoosierhub.server.service.profile.ProfileService;

class UserServiceTest {

  private UserService userService;
  private UserRepository userRepository;
  private PasswordEncoder passwordEncoder;
  private EmailService emailService;
  private JwtTokenUtil jwtTokenUtil;
  private ProfileService profileService;

  @BeforeEach
  void setUp() {
    userRepository = mock(UserRepository.class);
    passwordEncoder = mock(PasswordEncoder.class);
    emailService = mock(EmailService.class);
    jwtTokenUtil = mock(JwtTokenUtil.class);
    profileService = mock(ProfileService.class);
    NetworkConfigConstants networkConfigConstants = mock(NetworkConfigConstants.class);
    when(networkConfigConstants.getClient())
        .thenReturn(mock(NetworkConfigConstants.ClientNetworkProperties.class));
    when(networkConfigConstants.getClient().getHost()).thenReturn("http://localhost:3000");
    userService =
        new UserService(
            passwordEncoder,
            userRepository,
            emailService,
            jwtTokenUtil,
            networkConfigConstants,
            profileService);
  }

  @Test
  void registerUserWithValidData() throws UserValidationException {
    User user = new User();
    user.setUserIdForTestsOnly("userId");
    user.setUsername("validUser");
    user.setEmail("valid@example.com");
    user.setPassword("ValidPass123!");
    user.setFirstName("John");
    user.setLastName("Doe");

    when(userRepository.save(any(User.class))).thenReturn(user);
    when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
    doNothing().when(profileService).createProfile(any(Profile.class));

    Map<String, String> result = userService.registerUser(user);

    assertEquals("validUser", result.get("username"));
    assertEquals("valid@example.com", result.get("email"));
    verify(userRepository).save(any(User.class));
  }

  @Test
  void registerUserWithExistingUsername() {
    User user = new User();
    user.setUsername("existingUser");
    user.setEmail("new@example.com");
    user.setPassword("ValidPass123!");
    user.setFirstName("John");
    user.setLastName("Doe");

    when(userRepository.findByUsername("existingUser")).thenReturn(Optional.of(user));

    assertThrows(UserValidationException.class, () -> userService.registerUser(user));
  }

  @Test
  void registerUserWithExistingEmail() {
    User user = new User();
    user.setUsername("newUser");
    user.setEmail("existing@example.com");
    user.setPassword("ValidPass123!");
    user.setFirstName("John");
    user.setLastName("Doe");

    when(userRepository.findByEmail("existing@example.com")).thenReturn(Optional.of(user));

    assertThrows(UserValidationException.class, () -> userService.registerUser(user));
  }

  @Test
  void initiatePasswordResetWithValidEmail() throws UserValidationException {
    User user = new User();
    user.setEmail("valid@example.com");

    when(userRepository.findByEmail("valid@example.com")).thenReturn(Optional.of(user));

    userService.initiatePasswordReset("valid@example.com");

    verify(userRepository).save(any(User.class));
    verify(emailService).sendEmail(eq("valid@example.com"), anyString(), anyString());
  }

  @Test
  void initiatePasswordResetWithInvalidEmail() {
    when(userRepository.findByEmail("invalid@example.com")).thenReturn(Optional.empty());

    assertThrows(
        UserValidationException.class,
        () -> userService.initiatePasswordReset("invalid@example.com"));
  }

  @Test
  void verifyResetTokenAndResetPasswordWithValidToken() throws UserValidationException {
    User user = new User();
    user.setResetPasswordToken("validToken");
    user.setResetPasswordTokenExpirationTime(System.currentTimeMillis() + 3600000);

    when(userRepository.findByResetPasswordToken("validToken")).thenReturn(Optional.of(user));
    when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");

    userService.verifyResetTokenAndResetPassword("validToken", "newPassword");

    verify(userRepository).save(any(User.class));
  }

  @Test
  void verifyResetTokenAndResetPasswordWithInvalidToken() {
    when(userRepository.findByResetPasswordToken("invalidToken")).thenReturn(Optional.empty());

    assertThrows(
        UserValidationException.class,
        () -> userService.verifyResetTokenAndResetPassword("invalidToken", "newPassword"));
  }

  @Test
  void refreshTokenWithValidToken() throws UserValidationException {
    when(jwtTokenUtil.refreshToken("validToken")).thenReturn("newToken");

    String newToken = userService.refreshToken("validToken");

    assertEquals("newToken", newToken);
  }

  @Test
  void logoutWithValidToken() throws UserValidationException {
    when(jwtTokenUtil.validateToken("validToken")).thenReturn(true);
    userService.logout("validToken");
    verify(jwtTokenUtil).invalidateToken("validToken");
  }
}

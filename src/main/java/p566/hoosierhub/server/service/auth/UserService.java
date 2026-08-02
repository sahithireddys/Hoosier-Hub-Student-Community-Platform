package p566.hoosierhub.server.service.auth;

import jakarta.validation.constraints.NotNull;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import p566.hoosierhub.server.model.Profile;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.model.UserRole;
import p566.hoosierhub.server.repository.UserRepository;
import p566.hoosierhub.server.security.JwtTokenUtil;
import p566.hoosierhub.server.security.NetworkConfigConstants;
import p566.hoosierhub.server.service.profile.ProfileService;

@Service
public class UserService {

  public static final int TOKEN_VALIDITY_TIME = 3600000;
  public static String CLIENT_BASE_URL;
  private final PasswordEncoder passwordEncoder;
  private final UserRepository userRepository;
  private final EmailService emailService;
  private final JwtTokenUtil jwtTokenUtil;
  private final ProfileService profileService;

  @Autowired
  public UserService(
      PasswordEncoder passwordEncoder,
      UserRepository userRepository,
      EmailService emailService,
      JwtTokenUtil jwtTokenUtil,
      NetworkConfigConstants networkConfigConstants,
      ProfileService profileService) {
    this.passwordEncoder = passwordEncoder;
    this.userRepository = userRepository;
    this.emailService = emailService;
    this.jwtTokenUtil = jwtTokenUtil;
    CLIENT_BASE_URL = networkConfigConstants.getClient().getHost();
    this.profileService = profileService;
  }

  private static void nameValidation(User user) throws UserValidationException {
    if (user.getFirstName() == null || user.getFirstName().isEmpty()) {
      throw new UserValidationException("First name cannot be empty");
    }
    if (user.getLastName() == null || user.getLastName().isEmpty()) {
      throw new UserValidationException("Last name cannot be empty");
    }
  }

  private static void emailAndUserNameValidation(User user) throws UserValidationException {
    if (user.getEmail() == null || user.getEmail().isEmpty()) {
      throw new UserValidationException("Email cannot be empty");
    }
    if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
      throw new UserValidationException("Invalid email format");
    }
    if (user.getUsername() == null || user.getUsername().isEmpty()) {
      throw new UserValidationException("Username cannot be empty");
    }
  }

  private static void passwordValidation(User user) throws UserValidationException {
    if (user.getPassword() == null || user.getPassword().isEmpty()) {
      throw new UserValidationException("Password cannot be empty");
    }
    if (user.getPassword().length() < 8) {
      throw new UserValidationException("Password must be at least 8 characters long");
    }
    if (!user.getPassword().matches(".*[A-Z].*")) {
      throw new UserValidationException("Password must contain at least one uppercase letter");
    }
    if (!user.getPassword().matches(".*[a-z].*")) {
      throw new UserValidationException("Password must contain at least one lowercase letter");
    }
    if (!user.getPassword().matches(".*[0-9].*")) {
      throw new UserValidationException("Password must contain at least one number");
    }
    if (!user.getPassword().matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
      throw new UserValidationException("Password must contain at least one special character");
    }
  }

  private static void setUserTokens(User user) {
    user.setVerified(false);
    user.setResetPasswordToken(null);
    user.setVerificationToken(null);
    user.setResetPasswordTokenExpirationTime(null);
    user.setVerificationTokenExpirationTime(null);
  }

  public Map<String, String> registerUser(User user) throws UserValidationException {
    validateUser(user);
    user.setRole(UserRole.USER);
    setUserTokens(user);
    user.setPassword(passwordEncoder.encode(user.getPassword()));
    User savedUser = userRepository.save(user);

    String userId = Objects.requireNonNull(savedUser.getUserId(), "User ID cannot be null");
    String username = Objects.requireNonNull(savedUser.getUsername(), "Username cannot be null");
    String email = Objects.requireNonNull(savedUser.getEmail(), "Email cannot be null");
    String firstName =
        Objects.requireNonNull(savedUser.getFirstName(), "First name cannot be null");
    String lastName = Objects.requireNonNull(savedUser.getLastName(), "Last name cannot be null");

    Profile profile = new Profile(savedUser);
    profileService.createProfile(profile);

    return Map.of(
        "userId",
        userId,
        "username",
        username,
        "email",
        email,
        "firstName",
        firstName,
        "lastName",
        lastName);
  }

  private void validateUser(User user) throws UserValidationException {
    emailAndUserNameValidation(user);
    passwordValidation(user);
    nameValidation(user);
    uniqueUserValidation(user);
  }

  private void uniqueUserValidation(User user) throws UserValidationException {
    if (userRepository.findByUsername(user.getUsername()).isPresent()) {
      throw new UserValidationException("Username already exists");
    }
    if (userRepository.findByEmail(user.getEmail()).isPresent()) {
      throw new UserValidationException("Email already exists");
    }
  }

  public void initiatePasswordReset(String email) throws UserValidationException {
    Optional<User> userOptional = userRepository.findByEmail(email);
    if (userOptional.isEmpty()) {
      throw new UserValidationException("User account with this email does not exist");
    }

    User user = userOptional.get();
    String resetToken = generateResetToken();
    user.setResetPasswordToken(resetToken);
    user.setResetPasswordTokenExpirationTime(
        System.currentTimeMillis() + TOKEN_VALIDITY_TIME); // 1 hour validity
    userRepository.save(user);

    String resetLink = CLIENT_BASE_URL + "/reset-password?token=" + resetToken;
    emailService.sendEmail(
        user.getEmail(),
        "Password Reset Request",
        "Click the following link to reset your password: " + resetLink);
  }

  private String generateResetToken() {
    SecureRandom secureRandom = new SecureRandom();
    byte[] tokenBytes = new byte[24];
    secureRandom.nextBytes(tokenBytes);
    return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
  }

  public void verifyResetTokenAndResetPassword(@NotNull String token, String newPassword)
      throws UserValidationException {
    if (token == null || token.isEmpty()) {
      throw new UserValidationException("Password reset token is required.");
    }
    Optional<User> userOptional = userRepository.findByResetPasswordToken(token);
    if (userOptional.isEmpty()) {
      throw new UserValidationException("Password reset request not found.");
    }

    User user = userOptional.get();

    if (user.getResetPasswordTokenExpirationTime() == null
        || user.getResetPasswordTokenExpirationTime() < System.currentTimeMillis()) {
      throw new UserValidationException("Password reset token has expired.");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    user.setResetPasswordToken(null);
    user.setResetPasswordTokenExpirationTime(null);
    userRepository.save(user);
  }

  public String refreshToken(String token) throws UserValidationException {
    return jwtTokenUtil.refreshToken(token);
  }

  public void logout(String token) throws UserValidationException {
    jwtTokenUtil.validateToken(token);
    jwtTokenUtil.invalidateToken(token);
  }
}

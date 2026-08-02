package p566.hoosierhub.server.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest;
import p566.hoosierhub.server.model.User;

@DataMongoTest
class UserRepositoryTest {

  @Autowired private UserRepository userRepository;

  @BeforeEach
  void setUp() {
    userRepository.deleteByUsername("username");
  }

  @AfterEach
  void tearDown() {
    userRepository.deleteByUsername("username");
  }

  @Test
  void findByUsernameReturnsUser() {
    User user = new User("username", "password", "email@example.com", "First", "Last");
    userRepository.save(user);

    Optional<User> foundUser = userRepository.findByUsername("username");
    assertTrue(foundUser.isPresent());
    assertEquals("username", foundUser.get().getUsername());
  }

  @Test
  void findByUsernameReturnsEmptyWhenNotFound() {
    Optional<User> foundUser = userRepository.findByUsername("nonexistent");
    assertFalse(foundUser.isPresent());
  }

  @Test
  void findByEmailReturnsUser() {
    User user = new User("username", "password", "email@example.com", "First", "Last");
    userRepository.save(user);

    Optional<User> foundUser = userRepository.findByEmail("email@example.com");
    assertTrue(foundUser.isPresent());
    assertEquals("email@example.com", foundUser.get().getEmail());
  }

  @Test
  void findByEmailReturnsEmptyWhenNotFound() {
    Optional<User> foundUser = userRepository.findByEmail("nonexistent@example.com");
    assertFalse(foundUser.isPresent());
  }

  @Test
  void findByResetPasswordTokenReturnsUser() {
    User user = new User("username", "password", "email@example.com", "First", "Last");
    user.setResetPasswordToken("resetToken");
    userRepository.save(user);

    Optional<User> foundUser = userRepository.findByResetPasswordToken("resetToken");
    assertTrue(foundUser.isPresent());
    assertEquals("resetToken", foundUser.get().getResetPasswordToken());
  }

  @Test
  void findByResetPasswordTokenReturnsEmptyWhenNotFound() {
    Optional<User> foundUser = userRepository.findByResetPasswordToken("nonexistentToken");
    assertFalse(foundUser.isPresent());
  }

  @Test
  void findByVerificationTokenReturnsUser() {
    User user = new User("username", "password", "email@example.com", "First", "Last");
    user.setVerificationToken("verificationToken");
    userRepository.save(user);

    Optional<User> foundUser = userRepository.findByVerificationToken("verificationToken");
    assertTrue(foundUser.isPresent());
    assertEquals("verificationToken", foundUser.get().getVerificationToken());
  }

  @Test
  void findByVerificationTokenReturnsEmptyWhenNotFound() {
    Optional<User> foundUser = userRepository.findByVerificationToken("nonexistentToken");
    assertFalse(foundUser.isPresent());
  }
}

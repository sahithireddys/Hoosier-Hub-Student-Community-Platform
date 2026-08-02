package p566.hoosierhub.server.model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class UserTest {

  @Test
  void userConstructorInitializesFieldsCorrectly() {
    User user = new User("username", "password", "email@example.com", "First", "Last");
    assertEquals("username", user.getUsername());
    assertEquals("password", user.getPassword());
    assertEquals("email@example.com", user.getEmail());
    assertEquals("First", user.getFirstName());
    assertEquals("Last", user.getLastName());
  }

  @Test
  void defaultConstructorInitializesFieldsToNull() {
    User user = new User();
    assertNull(user.getUsername());
    assertNull(user.getPassword());
    assertNull(user.getEmail());
    assertNull(user.getFirstName());
    assertNull(user.getLastName());
  }

  @Test
  void setUsernameUpdatesUsername() {
    User user = new User();
    user.setUsername("newUsername");
    assertEquals("newUsername", user.getUsername());
  }

  @Test
  void setPasswordUpdatesPassword() {
    User user = new User();
    user.setPassword("newPassword");
    assertEquals("newPassword", user.getPassword());
  }

  @Test
  void setEmailUpdatesEmail() {
    User user = new User();
    user.setEmail("newEmail@example.com");
    assertEquals("newEmail@example.com", user.getEmail());
  }

  @Test
  void setFirstNameUpdatesFirstName() {
    User user = new User();
    user.setFirstName("NewFirstName");
    assertEquals("NewFirstName", user.getFirstName());
  }

  @Test
  void setLastNameUpdatesLastName() {
    User user = new User();
    user.setLastName("NewLastName");
    assertEquals("NewLastName", user.getLastName());
  }

  @Test
  void setResetPasswordTokenUpdatesToken() {
    User user = new User();
    user.setResetPasswordToken("newToken");
    assertEquals("newToken", user.getResetPasswordToken());
  }

  @Test
  void setResetPasswordTokenExpirationTimeUpdatesTime() {
    User user = new User();
    user.setResetPasswordTokenExpirationTime(123456789L);
    assertEquals(123456789L, user.getResetPasswordTokenExpirationTime());
  }

  @Test
  void setVerificationTokenUpdatesToken() {
    User user = new User();
    user.setVerificationToken("newVerificationToken");
    assertEquals("newVerificationToken", user.getVerificationToken());
  }

  @Test
  void setVerificationTokenExpirationTimeUpdatesTime() {
    User user = new User();
    user.setVerificationTokenExpirationTime(987654321L);
    assertEquals(987654321L, user.getVerificationTokenExpirationTime());
  }

  @Test
  void setVerifiedUpdatesVerificationStatus() {
    User user = new User();
    user.setVerified(true);
    assertTrue(user.isVerified());
  }

  @Test
  void setRoleUpdatesUserRole() {
    User user = new User();
    UserRole role = UserRole.ADMIN;
    user.setRole(role);
    assertEquals(role, user.getRole());
  }
}

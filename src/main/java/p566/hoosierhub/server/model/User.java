package p566.hoosierhub.server.model;

import jakarta.validation.constraints.NotBlank;
import java.util.Collection;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@Document(collection = "users")
public class User implements UserDetails {
  @Id private String userId;

  @Indexed(unique = true)
  @NotBlank(message = "Username is required")
  private String username;

  @NotBlank(message = "Password is required")
  private String password;

  @Indexed(unique = true)
  @NotBlank(message = "Email is required")
  private String email;

  @NotBlank(message = "First name is required")
  private String firstName;

  @NotBlank(message = "Last name is required")
  private String lastName;

  private UserRole role;

  @Indexed(unique = true)
  private String resetPasswordToken;

  private Long resetPasswordTokenExpirationTime;

  @Indexed(unique = true)
  private String verificationToken;

  private Long verificationTokenExpirationTime;
  private boolean isVerified;

  public User(String username, String password, String email, String firstName, String lastName) {
    this.username = username;
    this.password = password;
    this.email = email;
    this.firstName = firstName;
    this.lastName = lastName;
  }

  public User() {}

  public String getUserId() {
    return userId;
  }

  public void setUserIdForTestsOnly(String userId) {
    this.userId = userId;
  }

  @Override
  public String getUsername() {
    return username;
  }

  public void setUsername(String username) {
    this.username = username;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return List.of();
  }

  @Override
  public String getPassword() {
    return password;
  }

  public void setPassword(String password) {
    this.password = password;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String getResetPasswordToken() {
    return resetPasswordToken;
  }

  public void setResetPasswordToken(String resetPasswordToken) {
    this.resetPasswordToken = resetPasswordToken;
  }

  public Long getResetPasswordTokenExpirationTime() {
    return resetPasswordTokenExpirationTime;
  }

  public void setResetPasswordTokenExpirationTime(Long resetTokenExpirationTime) {
    this.resetPasswordTokenExpirationTime = resetTokenExpirationTime;
  }

  public String getVerificationToken() {
    return verificationToken;
  }

  public void setVerificationToken(String verificationToken) {
    this.verificationToken = verificationToken;
  }

  public Long getVerificationTokenExpirationTime() {
    return verificationTokenExpirationTime;
  }

  public void setVerificationTokenExpirationTime(Long verificationTokenExpirationTime) {
    this.verificationTokenExpirationTime = verificationTokenExpirationTime;
  }

  public boolean isVerified() {
    return isVerified;
  }

  public void setVerified(boolean verified) {
    isVerified = verified;
  }

  public UserRole getRole() {
    return role;
  }

  public void setRole(UserRole role) {
    this.role = role;
  }
}

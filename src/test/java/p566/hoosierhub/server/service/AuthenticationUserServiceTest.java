package p566.hoosierhub.server.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.repository.UserRepository;
import p566.hoosierhub.server.service.auth.AuthenticationUserService;

class AuthenticationUserServiceTest {

  private AuthenticationUserService authenticationUserService;
  private UserRepository userRepository;

  @BeforeEach
  void setUp() {
    userRepository = mock(UserRepository.class);
    authenticationUserService = new AuthenticationUserService(userRepository);
  }

  @Test
  void loadUserByUsernameWithExistingUser() {
    User user = new User();
    user.setUsername("existingUser");

    when(userRepository.findByUsername("existingUser")).thenReturn(Optional.of(user));

    UserDetails userDetails = authenticationUserService.loadUserByUsername("existingUser");

    assertEquals("existingUser", userDetails.getUsername());
  }

  @Test
  void loadUserByUsernameWithNonExistingUser() {
    when(userRepository.findByUsername("nonExistingUser")).thenReturn(Optional.empty());

    assertThrows(
        UsernameNotFoundException.class,
        () -> authenticationUserService.loadUserByUsername("nonExistingUser"));
  }

  @Test
  void loadUserByUsernameWithNullUsername() {
    assertThrows(
        UsernameNotFoundException.class, () -> authenticationUserService.loadUserByUsername(null));
  }
}

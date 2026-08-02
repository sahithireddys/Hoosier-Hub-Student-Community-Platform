package p566.hoosierhub.server.security;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtAuthenticationFilterTest {

  private AuthenticationManager authenticationManager;
  private JwtTokenUtil jwtTokenUtil;
  private JwtAuthenticationFilter jwtAuthenticationFilter;

  @BeforeEach
  void setUp() {
    authenticationManager = mock(AuthenticationManager.class);
    jwtTokenUtil = mock(JwtTokenUtil.class);
    jwtAuthenticationFilter = new JwtAuthenticationFilter(authenticationManager, jwtTokenUtil);
  }

  @Test
  void attemptAuthenticationWithValidCredentials() throws IOException {
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    when(request.getInputStream())
        .thenReturn(new MockServletInputStream("{\"username\":\"user\",\"password\":\"pass\"}"));

    when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
        .thenReturn(mock(Authentication.class));

    Authentication result = jwtAuthenticationFilter.attemptAuthentication(request, response);

    assertNotNull(result);
    verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
  }

  @Test
  void attemptAuthenticationWithInvalidCredentials() throws IOException {
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    when(request.getInputStream())
        .thenReturn(new MockServletInputStream("{\"username\":\"user\",\"password\":\"wrong\"}"));

    when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
        .thenThrow(new BadCredentialsException("Invalid credentials"));

    assertThrows(
        RuntimeException.class,
        () -> jwtAuthenticationFilter.attemptAuthentication(request, response));
  }

  @Test
  void successfulAuthenticationGeneratesToken() throws IOException {
    HttpServletRequest request = mock(HttpServletRequest.class);
    HttpServletResponse response = mock(HttpServletResponse.class);
    FilterChain chain = mock(FilterChain.class);
    Authentication authResult = mock(Authentication.class);
    UserDetails userDetails =
        User.withUsername("user").password("pass").authorities("ROLE_USER").build();
    when(authResult.getPrincipal()).thenReturn(userDetails);
    when(jwtTokenUtil.generateToken(anyString())).thenReturn("token");

    ServletOutputStream outputStream = mock(ServletOutputStream.class);
    when(response.getOutputStream()).thenReturn(outputStream);

    jwtAuthenticationFilter.successfulAuthentication(request, response, chain, authResult);

    verify(jwtTokenUtil).generateToken("user");
    verify(response).setContentType("application/json");
    verify(outputStream).write(any(byte[].class));
  }
}

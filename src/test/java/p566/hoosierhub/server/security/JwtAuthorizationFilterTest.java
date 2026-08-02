// File: src/test/java/p566/hoosierhub/server/security/JwtAuthorizationFilterTest.java
package p566.hoosierhub.server.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.lang.NonNull;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import p566.hoosierhub.server.service.auth.UserValidationException;

class JwtAuthorizationFilterTest {

  @Mock private HttpServletRequest request;
  @Mock private HttpServletResponse response;
  @Mock private FilterChain filterChain;
  @Mock private UserDetailsService userDetailsService;

  private AutoCloseable openMocks;
  private JwtTokenUtil jwtTokenUtil;
  private JwtAuthorizationFilter jwtAuthorizationFilter;

  @BeforeEach
  void init() {
    openMocks = MockitoAnnotations.openMocks(this);
    jwtTokenUtil = new JwtTokenUtil(new FakeJwtProperties());
    jwtAuthorizationFilter = new JwtAuthorizationFilter(jwtTokenUtil, userDetailsService);
  }

  @AfterEach
  void tearDown() throws Exception {
    SecurityContextHolder.clearContext();
    openMocks.close();
  }

  @Test
  void validTokenSetsAuthenticationInSecurityContext()
      throws IOException, ServletException, UserValidationException {
    String username = "testuser";
    String token = jwtTokenUtil.generateToken(username);
    when(request.getHeader("Authorization")).thenReturn("Bearer " + token);
    UserDetails userDetails =
        User.withUsername(username).password("password").authorities("ROLE_USER").build();
    when(userDetailsService.loadUserByUsername(username)).thenReturn(userDetails);

    jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

    assertNotNull(SecurityContextHolder.getContext().getAuthentication());
    assertEquals(username, SecurityContextHolder.getContext().getAuthentication().getName());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  void missingAuthorizationHeaderDoesNotSetAuthentication() throws IOException, ServletException {
    when(request.getHeader("Authorization")).thenReturn(null);

    jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

    assertNull(SecurityContextHolder.getContext().getAuthentication());
    verify(filterChain).doFilter(request, response);
  }

  // File: src/test/java/p566/hoosierhub/server/security/JwtAuthorizationFilterTest.java
  @Test
  void invalidTokenReturnsUnauthorizedResponse()
      throws IOException, ServletException, UserValidationException {
    String invalidToken = "Bearer invalid.token.value";
    when(request.getHeader("Authorization")).thenReturn(invalidToken);
    StringWriter stringWriter = new StringWriter();
    PrintWriter writer = new PrintWriter(stringWriter);
    when(response.getWriter()).thenReturn(writer);

    jwtAuthorizationFilter.doFilterInternal(request, response, filterChain);

    verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    verify(response).setContentType("application/json");
    writer.flush();
    String responseBody = stringWriter.toString();
    assertTrue(responseBody.contains("Invalid"));
    // Expect that the filter chain is not invoked for an invalid token.
    verify(filterChain, never()).doFilter(request, response);
  }

  private static class FakeJwtProperties extends JwtProperties {
    @Override
    @NonNull
    public String getSecret() {
      return "AnotherSecretKeyForAuthorizationFilterTest_1234567890";
    }
  }
}

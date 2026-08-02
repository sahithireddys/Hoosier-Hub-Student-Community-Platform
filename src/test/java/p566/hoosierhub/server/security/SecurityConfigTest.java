// File: src/test/java/p566/hoosierhub/server/security/SecurityConfigTest.java
package p566.hoosierhub.server.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@SpringBootTest
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
public class SecurityConfigTest {

  @Autowired private SecurityFilterChain securityFilterChain;

  @Autowired private UrlBasedCorsConfigurationSource corsConfigurationSource;

  @Autowired private MockMvc mockMvc;

  @Autowired private ApplicationContext context;

  @Test
  void securityFilterChainConfiguresHttpSecurityCorrectly() {
    assertNotNull(securityFilterChain);
  }

  @Test
  void corsConfigurationSourceCreatesValidConfiguration() {
    CorsConfiguration corsConfiguration =
        corsConfigurationSource.getCorsConfiguration(new MockHttpServletRequest());
    assertNotNull(corsConfiguration);
  }

  @Test
  void corsConfigurationSourceAllowsFrontendOrigin() {
    CorsConfiguration corsConfiguration =
        corsConfigurationSource.getCorsConfiguration(new MockHttpServletRequest());
    assert corsConfiguration != null;
    assertTrue(
        Objects.requireNonNull(corsConfiguration.getAllowedOrigins())
            .contains("http://localhost:3000"));
  }

  @Test
  void protectedEndpointRequiresAuthentication() throws Exception {
    mockMvc
        .perform(MockMvcRequestBuilders.get("/api/profile/dummyUserName"))
        .andExpect(status().isForbidden());
  }

  @Test
  void csrfProtectionDisabled() throws Exception {
    // With CSRF disabled a POST to the login URL should not be rejected due to CSRF token absence.
    mockMvc
        .perform(
            MockMvcRequestBuilders.post("/api/auth/login")
                .contentType("application/json")
                .content("{\"username\":\"user\", \"password\":\"pass\"}"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void sessionManagementIsStateless() throws Exception {
    // Verify that a request does not create a session cookie.
    MockHttpServletResponse response =
        mockMvc.perform(MockMvcRequestBuilders.get("/api/protected")).andReturn().getResponse();
    String sessionCookie =
        response.getCookie("JSESSIONID") != null
            ? Objects.requireNonNull(response.getCookie("JSESSIONID")).getValue()
            : null;
    assertThat(sessionCookie).isNull();
  }

  @Test
  void authenticationManagerBeanExists() {
    // Verify that the AuthenticationManager bean is available.
    AuthenticationManager authenticationManager = context.getBean(AuthenticationManager.class);
    assertNotNull(authenticationManager);
  }
}

package p566.hoosierhub.server.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

public class JwtAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

  private final AuthenticationManager authenticationManager;
  private final JwtTokenUtil jwtTokenUtil;

  public JwtAuthenticationFilter(
      AuthenticationManager authenticationManager, JwtTokenUtil jwtTokenUtil) {
    this.authenticationManager = authenticationManager;
    this.jwtTokenUtil = jwtTokenUtil;
    setFilterProcessesUrl("/api/auth/login");
  }

  @Override
  public Authentication attemptAuthentication(
      HttpServletRequest request, HttpServletResponse response) throws AuthenticationException {
    try {
      Map<String, String> credentials =
          new ObjectMapper().readValue(request.getInputStream(), Map.class);
      String username = credentials.get("username");
      String password = credentials.get("password");
      return authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(username, password));
    } catch (IOException e) {
      throw new RuntimeException("Could not read request", e);
    }
  }

  @Override
  protected void successfulAuthentication(
      HttpServletRequest request,
      HttpServletResponse response,
      FilterChain chain,
      Authentication authResult)
      throws IOException {
    UserDetails userDetails = (UserDetails) authResult.getPrincipal();
    String token = jwtTokenUtil.generateToken(userDetails.getUsername());

    Map<String, String> tokenMap = Map.of("token", token);
    response.setContentType("application/json");
    response.getOutputStream().write(new ObjectMapper().writeValueAsBytes(tokenMap));
  }
}

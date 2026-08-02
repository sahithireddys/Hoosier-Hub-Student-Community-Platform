package p566.hoosierhub.server.security;

import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import p566.hoosierhub.server.service.auth.AuthenticationUserService;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

  private final JwtTokenUtil jwtTokenUtil;
  private final AuthenticationUserService authenticationUserService;
  private final NetworkConfigConstants networkConfigConstants;

  public SecurityConfig(
      JwtTokenUtil jwtTokenUtil,
      AuthenticationUserService authenticationUserService,
      NetworkConfigConstants networkConfigConstants) {
    this.jwtTokenUtil = jwtTokenUtil;
    this.authenticationUserService = authenticationUserService;
    this.networkConfigConstants = networkConfigConstants;
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(
        List.of(networkConfigConstants.getClient().getHost(), "http://localhost:3000"));
    configuration.setAllowedMethods(networkConfigConstants.getClient().getAllowedMethodsList());
    configuration.setAllowedHeaders(networkConfigConstants.getClient().getAllowedHeadersList());
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  @Bean
  public SecurityFilterChain securityFilterChain(
      HttpSecurity http, AuthenticationManager authenticationManager) throws Exception {
    JwtAuthenticationFilter jwtAuthenticationFilter =
        new JwtAuthenticationFilter(authenticationManager, jwtTokenUtil);
    jwtAuthenticationFilter.setFilterProcessesUrl(NetworkConfigConstants.LOGIN_PATH);
    http.csrf(AbstractHttpConfigurer::disable)
        .cors(Customizer.withDefaults())
        .sessionManagement(
            session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(NetworkConfigConstants.PUBLIC_URLS)
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .addFilter(jwtAuthenticationFilter)
        .addFilterBefore(
            new JwtAuthorizationFilter(jwtTokenUtil, authenticationUserService),
            JwtAuthenticationFilter.class)
        .formLogin(AbstractHttpConfigurer::disable)
        .httpBasic(AbstractHttpConfigurer::disable);
    return http.build();
  }

  @Bean
  public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig)
      throws Exception {
    return authConfig.getAuthenticationManager();
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }
}

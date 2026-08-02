package p566.hoosierhub.server.security;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.util.StringUtils;

/**
 * Configuration properties for JWT authentication. Binds properties with the 'jwt' prefix from
 * application configurations.
 */
@Configuration
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
  private String secret;

  /**
   * Get the secret key used to sign JWTs.
   *
   * @return the secret key
   */
  @NonNull
  public String getSecret() {
    return secret;
  }

  public void setSecret(String secret) {
    this.secret = secret;
  }

  @PostConstruct
  public void validateSecret() {
    if (!StringUtils.hasText(secret)) {
      throw new IllegalStateException("JWT secret must not be empty");
    }
    if (secret.length() < 32) {
      throw new IllegalStateException(
          "JWT secret should be at least 32 characters long for security");
    }
  }
}

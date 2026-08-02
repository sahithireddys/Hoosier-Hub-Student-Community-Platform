package p566.hoosierhub.server.security;

import java.util.List;
import java.util.stream.Stream;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "network")
public class NetworkConfigConstants {
  public static final String LOGIN_PATH = "/api/auth/login";
  static final String[] PUBLIC_URLS = {
    "/api/auth/register",
    "/api/auth/login",
    "/api/auth/forgot-password",
    "/api/auth/reset-password",
    "/api/health",
    "/api/chat/events"
  };
  private ClientNetworkProperties client;

  public ClientNetworkProperties getClient() {
    return client;
  }

  public void setClient(ClientNetworkProperties client) {
    this.client = client;
  }

  public static class ClientNetworkProperties {
    private String host;
    private String allowedMethods;
    private String allowedHeaders;

    public String getHost() {
      return host;
    }

    public void setHost(String host) {
      this.host = host;
    }

    public String getAllowedMethods() {
      return allowedMethods;
    }

    public void setAllowedMethods(String allowedMethods) {
      this.allowedMethods = allowedMethods;
    }

    public List<String> getAllowedMethodsList() {
      return Stream.of(allowedMethods.split(",")).map(String::trim).toList();
    }

    public String getAllowedHeaders() {
      return allowedHeaders;
    }

    public void setAllowedHeaders(String allowedHeaders) {
      this.allowedHeaders = allowedHeaders;
    }

    public List<String> getAllowedHeadersList() {
      return Stream.of(allowedHeaders.split(",")).map(String::trim).toList();
    }
  }
}

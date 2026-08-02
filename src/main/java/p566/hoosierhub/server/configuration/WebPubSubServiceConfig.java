package p566.hoosierhub.server.configuration;

import com.azure.messaging.webpubsub.WebPubSubServiceClient;
import com.azure.messaging.webpubsub.WebPubSubServiceClientBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebPubSubServiceConfig {

  private final WebPubSubServiceConstants webPubSubServiceConstants;

  public WebPubSubServiceConfig(WebPubSubServiceConstants webPubSubServiceConstants) {
    this.webPubSubServiceConstants = webPubSubServiceConstants;
  }

  @Bean
  public WebPubSubServiceClient webPubSubServiceClient() {
    return new WebPubSubServiceClientBuilder()
        .connectionString(webPubSubServiceConstants.getConnectionString())
        .hub(webPubSubServiceConstants.getHubName())
        .buildClient();
  }
}

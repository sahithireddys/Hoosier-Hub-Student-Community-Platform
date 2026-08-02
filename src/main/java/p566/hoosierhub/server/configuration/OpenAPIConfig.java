package p566.hoosierhub.server.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {
  @Bean
  public OpenAPI customOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("HoosierHub API")
                .version("1.0.0")
                .description("HoosierHub is a platform for sharing and discovering people at IU.")
                .termsOfService("https://localhost:8080/terms")
                .contact(
                    new Contact()
                        .name("HoosierHub Team")
                        .email("manandi@iu.edu")
                        .url("http://localhost:8080"))
                .license(null));
  }
}

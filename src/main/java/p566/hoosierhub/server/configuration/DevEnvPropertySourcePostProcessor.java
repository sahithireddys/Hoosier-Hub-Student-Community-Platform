package p566.hoosierhub.server.configuration;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

public class DevEnvPropertySourcePostProcessor implements EnvironmentPostProcessor {

  private static final Logger logger =
      LoggerFactory.getLogger(DevEnvPropertySourcePostProcessor.class);
  private static final String DOTENV_PROPERTY_SOURCE_NAME = "dotenv";

  @Override
  public void postProcessEnvironment(
      ConfigurableEnvironment environment, SpringApplication application) {
    Map<String, Object> dotenvProperties = loadDotenvFile();
    if (!dotenvProperties.isEmpty()) {
      environment
          .getPropertySources()
          .addFirst(new MapPropertySource(DOTENV_PROPERTY_SOURCE_NAME, dotenvProperties));
    }
  }

  private Map<String, Object> loadDotenvFile() {
    Map<String, Object> properties = new HashMap<>();
    try (Stream<String> lines = Files.lines(Paths.get(".env"))) {
      lines
          .map(String::trim)
          .filter(line -> !line.startsWith("#") && line.contains("="))
          .forEach(
              line -> {
                String[] tokens = line.split("=", 2);
                String key = tokens[0].trim();
                String value = tokens[1].trim();
                properties.put(key, value);
              });
    } catch (IOException e) {
      // In production, a missing .env file is normal; log at debug level.
      logger.info("Optional .env file not found: {}", e.getMessage());
    }
    return properties;
  }
}

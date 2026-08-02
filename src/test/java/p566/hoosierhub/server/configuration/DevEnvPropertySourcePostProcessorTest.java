package p566.hoosierhub.server.configuration;

import static org.mockito.Mockito.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;

class DevEnvPropertySourcePostProcessorTest {

  private DevEnvPropertySourcePostProcessor postProcessor;
  private ConfigurableEnvironment environment;
  private SpringApplication application;
  private MutablePropertySources propertySources;

  @BeforeEach
  void setUp() {
    postProcessor = new DevEnvPropertySourcePostProcessor();
    environment = mock(ConfigurableEnvironment.class);
    application = mock(SpringApplication.class);
    propertySources = mock(MutablePropertySources.class);
    when(environment.getPropertySources()).thenReturn(propertySources);
  }

  @Test
  void dotenvFileIsLoadedAndAddedToEnvironment() throws IOException {
    Map<String, Object> dotenvProperties = new HashMap<>();
    dotenvProperties.put("KEY", "value");

    try (MockedStatic<Files> filesMockedStatic = mockStatic(Files.class)) {
      filesMockedStatic
          .when(() -> Files.lines(Paths.get(".env")))
          .thenReturn(Stream.of("KEY=value"));

      postProcessor.postProcessEnvironment(environment, application);

      verify(propertySources).addFirst(any(PropertySource.class));
    }
  }

  @Test
  void missingDotenvFileIsHandledGracefully() throws IOException {
    try (MockedStatic<Files> filesMockedStatic = mockStatic(Files.class)) {
      filesMockedStatic
          .when(() -> Files.lines(Paths.get(".env")))
          .thenThrow(new IOException("File not found"));

      postProcessor.postProcessEnvironment(environment, application);

      verify(propertySources, never()).addFirst(any(PropertySource.class));
    }
  }

  @Test
  void emptyDotenvFileDoesNotAddPropertySource() throws IOException {
    try (MockedStatic<Files> filesMockedStatic = mockStatic(Files.class)) {
      filesMockedStatic.when(() -> Files.lines(Paths.get(".env"))).thenReturn(Stream.empty());

      postProcessor.postProcessEnvironment(environment, application);

      verify(propertySources, never()).addFirst(any(PropertySource.class));
    }
  }

  @Test
  void dotenvFileWithCommentsAndEmptyLinesIsIgnored() throws IOException {
    try (MockedStatic<Files> filesMockedStatic = mockStatic(Files.class)) {
      filesMockedStatic
          .when(() -> Files.lines(Paths.get(".env")))
          .thenReturn(Stream.of("# comment", "", "KEY=value"));

      postProcessor.postProcessEnvironment(environment, application);

      verify(propertySources).addFirst(any(PropertySource.class));
    }
  }
}

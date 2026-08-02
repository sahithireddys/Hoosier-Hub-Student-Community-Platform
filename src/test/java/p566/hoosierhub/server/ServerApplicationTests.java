package p566.hoosierhub.server;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
class ServerApplicationTests {

  @Test
  @DirtiesContext
  void contextLoads() {}

  @Test
  @DirtiesContext
  void mainMethodStartsApplicationSuccessfully() {
    assertDoesNotThrow(() -> ServerApplication.main(new String[] {}));
  }
}

package p566.hoosierhub.server.security;

import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class MockServletInputStream extends ServletInputStream {

  private final ByteArrayInputStream byteArrayInputStream;

  public MockServletInputStream(String body) {
    this.byteArrayInputStream = new ByteArrayInputStream(body.getBytes());
  }

  @Override
  public boolean isFinished() {
    return byteArrayInputStream.available() == 0;
  }

  @Override
  public boolean isReady() {
    return true;
  }

  @Override
  public void setReadListener(ReadListener readListener) {
    throw new UnsupportedOperationException();
  }

  @Override
  public int read() throws IOException {
    return byteArrayInputStream.read();
  }
}

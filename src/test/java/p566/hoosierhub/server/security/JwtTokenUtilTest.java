package p566.hoosierhub.server.security;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.security.Key;
import java.util.Date;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import p566.hoosierhub.server.service.auth.UserValidationException;

class JwtTokenUtilTest {

  @Mock private JwtProperties jwtProperties;

  private JwtTokenUtil jwtTokenUtil;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    when(jwtProperties.getSecret()).thenReturn("mysecretkeymysecretkeymysecretkeymysecretkey");
    jwtTokenUtil = new JwtTokenUtil(jwtProperties);
  }

  @Test
  void generateToken_createsValidToken() {
    String token = jwtTokenUtil.generateToken("testuser");
    assertNotNull(token);
  }

  @Test
  void getUsernameFromToken_returnsUsername() throws UserValidationException {
    String token = jwtTokenUtil.generateToken("testuser");
    String username = jwtTokenUtil.getUsernameFromToken(token);
    assertEquals("testuser", username);
  }

  @Test
  void getUsernameFromToken_throwsExceptionForExpiredToken() {
    String expiredToken = "expiredToken";
    assertThrows(
        UserValidationException.class, () -> jwtTokenUtil.getUsernameFromToken(expiredToken));
  }

  @Test
  void validateToken_returnsTrueForValidToken() throws UserValidationException {
    String token = jwtTokenUtil.generateToken("testuser");
    assertTrue(jwtTokenUtil.validateToken(token));
  }

  @Test
  void validateToken_throwsExceptionForExpiredToken() {
    String username = "testuser";
    String secret = "mysecretkeymysecretkeymysecretkeymysecretkey";
    Key key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(secret.getBytes());
    String expiredToken =
        io.jsonwebtoken.Jwts.builder()
            .setSubject(username)
            .setIssuedAt(new Date(System.currentTimeMillis() - 3600000 - 1000))
            .setExpiration(new Date(System.currentTimeMillis() - 1000))
            .setId(java.util.UUID.randomUUID().toString())
            .signWith(key, io.jsonwebtoken.SignatureAlgorithm.HS256)
            .compact();
    assertThrows(UserValidationException.class, () -> jwtTokenUtil.validateToken(expiredToken));
  }

  @Test
  void validateToken_throwsExceptionForInvalidToken() {
    String username = "testuser";
    String secret = "mysecretkeymysecretkeymysecretkeymysecretkey";
    Key key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(secret.getBytes());
    String invalidToken =
        io.jsonwebtoken.Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis() - 3600000 - 1000))
                .setExpiration(new Date(System.currentTimeMillis() - 1000))
                .setId(java.util.UUID.randomUUID().toString())
                .signWith(key, io.jsonwebtoken.SignatureAlgorithm.HS256)
                .compact()
            + "invalid";
    assertThrows(UserValidationException.class, () -> jwtTokenUtil.validateToken(invalidToken));
  }

  @Test
  void refreshToken_generatesNewToken() throws UserValidationException {
    String token = jwtTokenUtil.generateToken("testuser");
    String newToken = jwtTokenUtil.refreshToken(token);
    assertNotNull(newToken);
    assertNotEquals(token, newToken);
  }

  // In file `src/test/java/p566/hoosierhub/server/security/JwtTokenUtilTest.java`

  @Test
  void expiredTokenThrowsUserValidationException() {
    String username = "testuser";
    String secret = "mysecretkeymysecretkeymysecretkeymysecretkey"; // same as mocked jwtProperties
    Key key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(secret.getBytes());
    String expiredToken =
        io.jsonwebtoken.Jwts.builder()
            .setSubject(username)
            .setIssuedAt(new Date(System.currentTimeMillis() - 3600000 - 1000))
            .setExpiration(new Date(System.currentTimeMillis() - 1000))
            .setId(java.util.UUID.randomUUID().toString())
            .signWith(key, io.jsonwebtoken.SignatureAlgorithm.HS256)
            .compact();
    UserValidationException exception =
        assertThrows(
            UserValidationException.class, () -> jwtTokenUtil.getUsernameFromToken(expiredToken));
    assertTrue(exception.getMessage().toLowerCase().contains("expired"));
  }

  @Test
  void refreshTokenWithExpiredTokenThrowsUserValidationException() {
    String username = "testuser";
    String secret = "mysecretkeymysecretkeymysecretkeymysecretkey"; // same as mocked jwtProperties
    Key key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(secret.getBytes());
    String expiredToken =
        io.jsonwebtoken.Jwts.builder()
            .setSubject(username)
            .setIssuedAt(new Date(System.currentTimeMillis() - 3600000 - 1000))
            .setExpiration(new Date(System.currentTimeMillis() - 1000))
            .setId(java.util.UUID.randomUUID().toString())
            .signWith(key, io.jsonwebtoken.SignatureAlgorithm.HS256)
            .compact();
    UserValidationException exception =
        assertThrows(UserValidationException.class, () -> jwtTokenUtil.refreshToken(expiredToken));
    assertTrue(exception.getMessage().toLowerCase().contains("expired"));
  }
}

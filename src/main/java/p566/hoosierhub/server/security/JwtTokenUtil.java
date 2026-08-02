package p566.hoosierhub.server.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.security.Key;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import p566.hoosierhub.server.service.auth.UserValidationException;

@Component
public class JwtTokenUtil {
  private static final Logger logger = LoggerFactory.getLogger(JwtTokenUtil.class);
  private static final long EXPIRATION_TIME = 3600000; // 1 hour in milliseconds

  private final Key key;
  private final Set<String> blockedTokens;

  public JwtTokenUtil(JwtProperties jwtProperties) {
    this.blockedTokens = new HashSet<String>();
    String secret = jwtProperties.getSecret();
    if (secret == null || secret.trim().isEmpty()) {
      throw new IllegalStateException(
          "Environment variable JWT_SECRET is missing in the application environment! "
              + "The application cannot start.");
    }
    this.key = Keys.hmacShaKeyFor(secret.getBytes());
  }

  public String generateToken(String username) {
    return Jwts.builder()
        .setSubject(username)
        .setIssuedAt(new Date())
        .setIssuer("HoosierHub-Server")
        .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
        .setId(UUID.randomUUID().toString()) // unique claim to ensure token uniqueness
        .signWith(key, SignatureAlgorithm.HS256)
        .compact();
  }

  public String getUsernameFromToken(String token) throws UserValidationException {
    try {
      return Jwts.parserBuilder()
          .setSigningKey(key)
          .build()
          .parseClaimsJws(token)
          .getBody()
          .getSubject();
    } catch (ExpiredJwtException e) {
      throw new UserValidationException("Token expired: {}" + e.getMessage());
    } catch (JwtException e) {
      throw new UserValidationException("Invalid JWT token: " + e.getMessage());
    }
  }

  public boolean validateToken(String token) throws UserValidationException {
    try {
      if (this.blockedTokens.contains(token)) {
        throw new UserValidationException("Token is blocked");
      }
      Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
      return true;
    } catch (ExpiredJwtException e) {
      throw new UserValidationException("Token expired: " + e.getMessage());
    } catch (JwtException | IllegalArgumentException e) {
      throw new UserValidationException("Invalid token: " + e.getMessage());
    }
  }

  public String refreshToken(String token) throws UserValidationException {
    String username = getUsernameFromToken(token);
    return generateToken(username);
  }

  public void invalidateToken(String token) {
    this.blockedTokens.add(token);
  }
}

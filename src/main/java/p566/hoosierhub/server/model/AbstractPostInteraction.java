package p566.hoosierhub.server.model;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;

public abstract class AbstractPostInteraction {
  @Id private String id;
  private String postId;
  private String userId;
  private LocalDateTime timestamp = LocalDateTime.now();

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getPostId() {
    return postId;
  }

  public void setPostId(String postId) {
    this.postId = postId;
  }

  public String getUserId() {
    return userId;
  }

  public void setUserId(String userId) {
    this.userId = userId;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(LocalDateTime timestamp) {
    this.timestamp = timestamp;
  }
}

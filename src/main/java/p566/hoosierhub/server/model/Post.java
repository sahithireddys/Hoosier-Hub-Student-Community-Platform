package p566.hoosierhub.server.model;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "posts")
public class Post {
  @Id private String postId;

  @DBRef private User user;
  private String content;
  private String imageBlobRef;
  private String context;
  private LocalDateTime created;

  public Post() {}

  public Post(User user, String content, String imageBlobRef, String context) {
    this.user = user;
    this.content = content;
    this.imageBlobRef = imageBlobRef;
    this.created = LocalDateTime.now();
    this.context = context;
  }

  public String getPostId() {
    return postId;
  }

  public void setPostId(String postId) {
    this.postId = postId;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  public String getImageBlobRef() {
    return imageBlobRef;
  }

  public void setImageBlobRef(String imageBlobRef) {
    this.imageBlobRef = imageBlobRef;
  }

  public LocalDateTime getCreated() {
    return created;
  }

  public void setCreated(LocalDateTime created) {
    this.created = created;
  }

  public String getContext() {
    return context;
  }

  public void setContext(String context) {
    this.context = context;
  }
}

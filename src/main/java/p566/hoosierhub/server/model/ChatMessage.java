package p566.hoosierhub.server.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "chat_messages")
public class ChatMessage {
  @DBRef private User user;
  private String body;
  private Instant timestamp;
  @Id private String id;
  private String conversationId;

  public ChatMessage(String conversationId, User user, String body, Instant now) {
    this.conversationId = conversationId;
    this.user = user;
    this.body = body;
    this.timestamp = now;
  }

  public String getId() {
    return id;
  }

  public ChatMessage() {}

  public Instant getTimestamp() {
    return timestamp;
  }

  public void setTimestamp(Instant timestamp) {
    this.timestamp = timestamp;
  }

  public String getBody() {
    return body;
  }

  public void setBody(String body) {
    this.body = body;
  }

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
  }

  public String getConversationId() {
    return conversationId;
  }

  public void setConversationId(String conversationId) {
    this.conversationId = conversationId;
  }
}

package p566.hoosierhub.server.service.chat;

import com.azure.messaging.webpubsub.WebPubSubServiceClient;
import com.azure.messaging.webpubsub.models.WebPubSubContentType;
import com.nimbusds.jose.shaded.gson.JsonElement;
import com.nimbusds.jose.shaded.gson.JsonParser;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import p566.hoosierhub.server.model.ChatMessage;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.repository.ChatMessageRepository;
import p566.hoosierhub.server.repository.UserRepository;
import p566.hoosierhub.server.service.auth.UserValidationException;

@Service
public class ChatMessageService {
  private final ChatMessageRepository chatMessageRepository;
  private final WebPubSubServiceClient webPubSubServiceClient;
  private final UserRepository userRepository;

  public ChatMessageService(
      ChatMessageRepository chatMessageRepository,
      WebPubSubServiceClient webPubSubServiceClient,
      UserRepository userRepository) {
    this.chatMessageRepository = chatMessageRepository;
    this.webPubSubServiceClient = webPubSubServiceClient;
    this.userRepository = userRepository;
  }

  public void saveMessage(String type, String user, String body) throws UserValidationException {
    if ("azure.webpubsub.user.message".equals(type)) {
      if (body == null || body.isEmpty()) {
        return;
      }
      if (user == null || user.isEmpty()) {
        return;
      }
      JsonElement jsonElement = JsonParser.parseString(body);
      String conversationId = jsonElement.getAsJsonObject().get("conversationId").getAsString();
      if (conversationId == null || conversationId.isEmpty()) {
        return;
      }
      Optional<User> userOptional = userRepository.findByUsername(user);
      User foundUser = userOptional.orElseThrow(() -> new UserValidationException("Invalid user."));
      String bodyMessage = jsonElement.getAsJsonObject().get("text").getAsString();
      if (bodyMessage == null || bodyMessage.isEmpty()) {
        return;
      }
      ChatMessage message = new ChatMessage(conversationId, foundUser, bodyMessage, Instant.now());
      chatMessageRepository.save(message);
      webPubSubServiceClient.sendToGroup(
          conversationId, body, WebPubSubContentType.APPLICATION_JSON);
    }
  }

  public List<Map<String, String>> getHistory(String conversationId, int limit, String username)
      throws UserValidationException {
    if (conversationId == null || conversationId.isEmpty()) {
      return List.of();
    }
    if (limit <= 0) {
      limit = 50;
    }
    if (limit > 100) {
      limit = 100;
    }
    if (username == null || username.isEmpty()) {
      throw new UserValidationException("Invalid username. Ensure you are logged in.");
    }
    if (!chatMessageRepository.existsByConversationId(conversationId)) {
      throw new UserValidationException("Invalid conversation ID.");
    }
    Optional<User> userOptional = userRepository.findByUsername(username);
    User foundUser = userOptional.orElseThrow(() -> new UserValidationException("Invalid user."));
    if (!conversationId.contains(foundUser.getUsername())) {
      throw new UserValidationException("User not in conversation.");
    }
    return chatMessageRepository
        .findTopByConversationIdOrderByTimestampDesc(conversationId, PageRequest.of(0, limit))
        .stream()
        .sorted(Comparator.comparing(ChatMessage::getTimestamp))
        .map(
            chatMessage ->
                Map.of(
                    "user",
                    chatMessage.getUser().getUsername(),
                    "body",
                    chatMessage.getBody(),
                    "timestamp",
                    chatMessage.getTimestamp().toString(),
                    "conversationId",
                    chatMessage.getConversationId(),
                    "id",
                    chatMessage.getId()))
        .collect(java.util.stream.Collectors.toList());
  }
}

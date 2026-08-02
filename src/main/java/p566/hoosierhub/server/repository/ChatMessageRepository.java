package p566.hoosierhub.server.repository;

import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import p566.hoosierhub.server.model.ChatMessage;

@Repository
public interface ChatMessageRepository extends MongoRepository<ChatMessage, String> {
  List<ChatMessage> findTopByConversationIdOrderByTimestampDesc(
      String conversationId, PageRequest of);

  boolean existsByConversationId(String conversationId);
}

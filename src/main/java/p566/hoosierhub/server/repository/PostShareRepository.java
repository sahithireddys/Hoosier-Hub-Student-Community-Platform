package p566.hoosierhub.server.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import p566.hoosierhub.server.model.PostShare;

public interface PostShareRepository extends MongoRepository<PostShare, String> {
  List<PostShare> findByPostId(String postId);

  boolean existsByPostIdAndUserId(String postId, String userId);
}

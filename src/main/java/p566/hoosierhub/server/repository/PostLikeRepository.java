package p566.hoosierhub.server.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import p566.hoosierhub.server.model.PostLike;

public interface PostLikeRepository extends MongoRepository<PostLike, String> {
  List<PostLike> findByPostId(String postId);

  boolean existsByPostIdAndUserId(String postId, String userId);
}

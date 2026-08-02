package p566.hoosierhub.server.repository;

import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import p566.hoosierhub.server.model.PostComment;

public interface PostCommentRepository extends MongoRepository<PostComment, String> {
  List<PostComment> findByPostId(String postId);
}

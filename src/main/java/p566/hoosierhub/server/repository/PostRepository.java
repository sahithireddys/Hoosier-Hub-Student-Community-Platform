package p566.hoosierhub.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import p566.hoosierhub.server.model.Post;
import p566.hoosierhub.server.model.User;

@Repository
public interface PostRepository extends MongoRepository<Post, String> {
  @Override
  @NonNull
  Optional<Post> findById(@NonNull String id);

  @NonNull
  Optional<List<Post>> findPostsByUser(@NonNull User user);

  Page<Post> findAllByOrderByCreatedDesc(Pageable pageable);

  List<Post> findPostsByContentContainingIgnoreCase(@NonNull String content);

  List<Post> findPostsByContext(@NonNull String context);
}

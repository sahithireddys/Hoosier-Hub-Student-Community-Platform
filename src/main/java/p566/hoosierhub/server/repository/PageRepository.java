package p566.hoosierhub.server.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import p566.hoosierhub.server.model.Page;
import p566.hoosierhub.server.model.User;

@Repository
public interface PageRepository extends MongoRepository<Page, String> {
  @Override
  @NonNull
  Optional<Page> findById(@NonNull String id);

  @NonNull
  Optional<Page> findByTitle(@NonNull String title);

  @NonNull
  Optional<Page> findByDescription(@NonNull String description);

  @NonNull
  List<Page> findPagesByUser(@NonNull User user);
}

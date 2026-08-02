// Java
package p566.hoosierhub.server.repository;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;
import p566.hoosierhub.server.model.Profile;

@Repository
public interface ProfileRepository extends MongoRepository<Profile, String> {
  @Override
  @NonNull
  Optional<Profile> findById(@NonNull String id);
}

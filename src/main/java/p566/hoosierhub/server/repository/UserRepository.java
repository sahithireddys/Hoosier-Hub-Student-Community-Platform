package p566.hoosierhub.server.repository;

import jakarta.validation.constraints.NotBlank;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import p566.hoosierhub.server.model.User;

public interface UserRepository extends MongoRepository<User, String> {

  Optional<User> findByUsername(String username);

  Optional<User> findByEmail(String email);

  Optional<User> findByResetPasswordToken(String token);

  Optional<User> findByVerificationToken(String token);

  List<User> findUsersByFirstNameContainingIgnoreCase(
      @NotBlank(message = "First name is required") String firstName);

  Collection<? extends User> findUsersByLastNameContainingIgnoreCase(
      @NotBlank(message = "Last name is required") String lastName);

  List<User> findUsersByUsernameContainingIgnoreCase(
      @NotBlank(message = "Username is required") String username);

  void deleteByUsername(String username);
}

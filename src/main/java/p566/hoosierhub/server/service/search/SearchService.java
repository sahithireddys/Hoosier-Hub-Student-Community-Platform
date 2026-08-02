package p566.hoosierhub.server.service.search;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import p566.hoosierhub.server.model.Post;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.repository.PostRepository;
import p566.hoosierhub.server.repository.UserRepository;
import p566.hoosierhub.server.service.media.MediaService;

@Service
public class SearchService {
  private final UserRepository userRepository;
  private final PostRepository postRepository;
  private final MediaService mediaService;

  public SearchService(
      UserRepository userRepository, PostRepository postRepository, MediaService mediaService) {
    this.userRepository = userRepository;
    this.postRepository = postRepository;
    this.mediaService = mediaService;
  }

  public Map<String, Map<String, String>> search(String query) {
    Map<String, Map<String, String>> searchResults = new HashMap<>();
    List<User> users = userRepository.findUsersByUsernameContainingIgnoreCase(query);
    users.addAll(userRepository.findUsersByFirstNameContainingIgnoreCase(query));
    users.addAll(userRepository.findUsersByLastNameContainingIgnoreCase(query));
    for (User user : users) {
      if (user == null) {
        continue;
      }
      Map<String, String> userDetails = new HashMap<>();
      userDetails.put("username", user.getUsername());
      userDetails.put("firstName", user.getFirstName());
      userDetails.put("lastName", user.getLastName());
      userDetails.put("type", "user");
      searchResults.put(user.getUsername(), userDetails);
    }

    List<Post> posts = postRepository.findPostsByContentContainingIgnoreCase(query);
    for (Post post : posts) {
      if (post == null) {
        continue;
      }
      Map<String, String> postDetails = new HashMap<>();
      postDetails.put("postId", post.getPostId());
      postDetails.put("content", post.getContent());
      postDetails.put(
          "imageURL",
          post.getImageBlobRef() == null ? "" : mediaService.getMediaURL(post.getImageBlobRef()));
      postDetails.put("type", "post");
      searchResults.put(post.getPostId(), postDetails);
    }
    return searchResults;
  }
}

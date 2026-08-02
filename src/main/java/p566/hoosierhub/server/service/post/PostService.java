package p566.hoosierhub.server.service.post;

import java.io.IOException;
import java.util.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import p566.hoosierhub.server.model.Post;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.repository.PostRepository;
import p566.hoosierhub.server.service.auth.AuthenticationUserService;
import p566.hoosierhub.server.service.auth.UserValidationException;
import p566.hoosierhub.server.service.page.PageService;

@Service
public class PostService {

  private final AuthenticationUserService authenticationUserService;
  private final PostImageService postImageService;
  private final PostRepository postRepository;
  private final PageService pageService;

  public PostService(
      AuthenticationUserService authenticationUserService,
      PostImageService postImageService,
      PostRepository postRepository,
      PageService pageService) {
    this.authenticationUserService = authenticationUserService;
    this.postImageService = postImageService;
    this.postRepository = postRepository;
    this.pageService = pageService;
  }

  public boolean createPost(MultipartFile image, String content, String username, String context)
      throws IOException {
    UserDetails user = authenticationUserService.loadUserByUsername(username);

    Post post = new Post((User) user, content, "", context);
    post.setPostId(UUID.randomUUID().toString());
    String imageBlobRef = postImageService.uploadPostImage(post.getPostId(), image);
    post.setImageBlobRef(imageBlobRef);
    postRepository.save(post);
    return true;
  }

  public Map<String, Object> getPostsByUsername(String userName) throws PostException {
    UserDetails user = authenticationUserService.loadUserByUsername(userName);
    if (user == null) {
      throw new PostException("User not found");
    }
    Optional<List<Post>> posts = postRepository.findPostsByUser((User) user);
    if (posts.isEmpty()) {
      throw new PostException("No posts found for user");
    }
    if (posts.get().isEmpty()) {
      throw new PostException("No posts found for user");
    }
    List<Post> postList = posts.get();
    List<Map<String, String>> postData =
        postList.stream()
            .map(
                post ->
                    Map.of(
                        "postId",
                        post.getPostId(),
                        "content",
                        post.getContent(),
                        "imageURL",
                        postImageService.getPostImageURL(post.getImageBlobRef()),
                        "context",
                        post.getContext()))
            .toList();
    return Map.of("posts", postData);
  }

  public Map<String, String> updatePostContent(String postId, String content, String username)
      throws PostException, UserValidationException {
    UserDetails user = authenticationUserService.loadUserByUsername(username);
    Optional<Post> postOptional = postRepository.findById(postId);
    if (postOptional.isEmpty()) {
      throw new PostException("Post not found");
    }
    Post post = postOptional.get();
    if (!post.getUser().getUsername().equals(user.getUsername())) {
      throw new UserValidationException("User not authorized to update this post");
    }
    if (!post.getContent().equals(content)) {
      post.setContent(content);
      postRepository.save(post);
      return Map.of("message", "Post updated successfully");
    } else {
      throw new PostException("No changes found in post content");
    }
  }

  public Map<String, Object> getPostsByPageId(String pageId) throws PostException {
    List<Post> posts = postRepository.findPostsByContext(pageId);
    if (posts.isEmpty()) {
      throw new PostException("No posts found for page");
    }
    List<Map<String, String>> postData =
        posts.stream()
            .map(
                post ->
                    Map.of(
                        "postId",
                        post.getPostId(),
                        "content",
                        post.getContent(),
                        "imageURL",
                        postImageService.getPostImageURL(post.getImageBlobRef())))
            .toList();
    return Map.of("posts", postData);
  }

  public void deletePost(String postId, String username)
      throws PostException, UserValidationException {
    if (postId == null || postId.isEmpty()) {
      throw new PostException("Post ID is required");
    }
    Optional<Post> postOptional = postRepository.findById(postId);
    if (postOptional.isEmpty()) {
      throw new PostException("Post not found");
    }
    Post post = postOptional.get();
    if (!Objects.equals(post.getContext(), "self")) {
      Map<String, List<Map<String, String>>> myPages = pageService.getMyPages(username);
      List<Map<String, String>> pages = myPages.get("pages");
      for (Map<String, String> page : pages) {
        if (page.get("pageId").equals(post.getContext())) {
          postRepository.delete(post);
          postImageService.deletePostImage(post.getImageBlobRef());
          return;
        }
      }
    }
    if (!post.getUser().getUsername().equals(username)) {
      throw new PostException("User not authorized to delete this post");
    }
    postRepository.delete(post);
    postImageService.deletePostImage(post.getImageBlobRef());
  }
}

package p566.hoosierhub.server.controller;

import java.io.IOException;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import p566.hoosierhub.server.service.auth.UserValidationException;
import p566.hoosierhub.server.service.post.PostException;
import p566.hoosierhub.server.service.post.PostService;

@RestController
@RequestMapping("/api/post")
public class PostController {
  private final PostService postService;

  public PostController(PostService postService) {
    this.postService = postService;
  }

  private static ResponseEntity<Map<String, String>> validateImageAndContent(
      MultipartFile image, String content) {
    if (image == null || image.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Image is required"));
    }
    if (image.getContentType() == null || !image.getContentType().startsWith("image/")) {
      return ResponseEntity.badRequest().body(Map.of("error", "Invalid image type"));
    }
    if (image.getOriginalFilename() == null || image.getSize() == 0) {
      return ResponseEntity.badRequest().body(Map.of("error", "Image is required"));
    }
    if (image.getSize() > 5 * 1024 * 1024) { // 5MB limit
      return ResponseEntity.badRequest().body(Map.of("error", "Image size exceeds 5MB"));
    }
    if (content == null || content.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Content is required"));
    }
    return null;
  }

  @PostMapping("/create")
  public ResponseEntity<Map<String, String>> createPost(
      @RequestParam("image") MultipartFile image,
      @RequestParam("content") String content,
      @RequestParam(defaultValue = "self", required = false) String context,
      Authentication authentication) {
    ResponseEntity<Map<String, String>> imageValidationResponse =
        validateImageAndContent(image, content);
    if (imageValidationResponse != null) return imageValidationResponse;
    String username = authentication.getName();
    if (username == null || username.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
    }
    boolean postCreated;
    try {
      postCreated = postService.createPost(image, content, username, context);
    } catch (IOException e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", e.getMessage()));
    }
    if (!postCreated) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Failed to create post"));
    }
    return ResponseEntity.ok(Map.of("message", "Post created successfully"));
  }

  @GetMapping("/posts")
  public ResponseEntity<Map<String, Object>> getPosts(Authentication authentication) {
    String userName = authentication.getName();
    if (userName == null || userName.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
    }
    return getAllPostsByUsername(userName);
  }

  private ResponseEntity<Map<String, Object>> getAllPostsByUsername(String userName) {
    try {
      Map<String, Object> posts = postService.getPostsByUsername(userName);
      return ResponseEntity.ok(posts);
    } catch (PostException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", e.getMessage()));
    }
  }

  @GetMapping("/posts/{username}")
  public ResponseEntity<Map<String, Object>> getPostsByUsername(@PathVariable String username) {
    return getAllPostsByUsername(username);
  }

  @GetMapping("/posts/page/{pageId}")
  public ResponseEntity<Map<String, Object>> getPostsByPageId(@PathVariable String pageId) {
    if (pageId == null || pageId.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Page ID is required"));
    }
    try {
      Map<String, Object> posts = postService.getPostsByPageId(pageId);
      return ResponseEntity.ok(posts);
    } catch (PostException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", e.getMessage()));
    }
  }

  @PutMapping("/update")
  public ResponseEntity<Map<String, String>> updatePostContent(
      @RequestBody Map<String, String> requestBody, Authentication authentication) {
    String postId = requestBody.get("postId");
    String content = requestBody.get("content");
    if (postId == null || postId.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Post ID is required"));
    }
    if (content == null || content.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Content is required"));
    }
    String username = authentication.getName();
    if (username == null || username.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
    }
    try {
      return ResponseEntity.ok().body(postService.updatePostContent(postId, content, username));
    } catch (PostException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    } catch (UserValidationException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", e.getMessage()));
    }
  }

  @DeleteMapping("/delete")
  public ResponseEntity<Map<String, String>> deletePost(
      @RequestBody Map<String, String> postData, Authentication authentication) {
    String postId = postData.get("postId");
    if (postId == null || postId.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Post ID is required"));
    }
    String username = authentication.getName();
    if (username == null || username.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Make sure you are logged in"));
    }
    try {
      postService.deletePost(postId, username);
      return ResponseEntity.ok(Map.of("message", "Post deleted successfully"));
    } catch (Exception e) {
      if (e instanceof PostException) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
      } else if (e instanceof UserValidationException) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
      } else {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(Map.of("error", e.getMessage()));
      }
    }
  }
}

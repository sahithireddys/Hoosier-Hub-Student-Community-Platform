package p566.hoosierhub.server.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import p566.hoosierhub.server.model.PostLike;
import p566.hoosierhub.server.service.LikeService;

@RestController
@RequestMapping("/api/post-like")
public class LikeController {

  private final LikeService likeService;

  @Autowired
  public LikeController(LikeService likeService) {
    this.likeService = likeService;
  }

  @PostMapping("/{postId}")
  public ResponseEntity<?> likePost(@PathVariable String postId, Authentication authentication) {
    likeService.likePost(postId, authentication.getName());
    return ResponseEntity.ok().body("Post liked");
  }

  @GetMapping("/{postId}")
  public ResponseEntity<?> getLikes(@PathVariable String postId) {
    List<PostLike> likes = likeService.getLikesByPostId(postId);
    List<String> users = likes.stream().map(PostLike::getUserId).collect(Collectors.toList());
    return ResponseEntity.ok(users);
  }
}

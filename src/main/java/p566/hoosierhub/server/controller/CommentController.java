package p566.hoosierhub.server.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import p566.hoosierhub.server.model.PostComment;
import p566.hoosierhub.server.service.CommentService;

@RestController
@RequestMapping("/api/post-comment")
public class CommentController {

  private final CommentService commentService;

  @Autowired
  public CommentController(CommentService commentService) {
    this.commentService = commentService;
  }

  @PostMapping("/{postId}")
  public ResponseEntity<?> commentOnPost(
      @PathVariable String postId,
      @RequestBody Map<String, String> body,
      Authentication authentication) {

    String content = body.get("content");
    String userId = authentication.getName();

    commentService.commentOnPost(postId, userId, content);
    return ResponseEntity.ok().body("Comment added");
  }

  @GetMapping("/{postId}")
  public ResponseEntity<?> getComments(@PathVariable String postId) {
    List<PostComment> comments = commentService.getCommentsByPostId(postId);

    List<Map<String, Object>> response =
        comments.stream()
            .map(
                comment -> {
                  Map<String, Object> map = new HashMap<>();
                  map.put("userId", comment.getUserId());
                  map.put("content", comment.getContent());
                  map.put("timestamp", comment.getTimestamp());
                  return map;
                })
            .collect(Collectors.toList());

    return ResponseEntity.ok(response);
  }
}

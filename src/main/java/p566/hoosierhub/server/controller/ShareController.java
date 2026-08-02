package p566.hoosierhub.server.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import p566.hoosierhub.server.model.PostShare;
import p566.hoosierhub.server.service.ShareService;

@RestController
@RequestMapping("/api/post-share")
public class ShareController {

  private final ShareService shareService;

  @Autowired
  public ShareController(ShareService shareService) {
    this.shareService = shareService;
  }

  @PostMapping("/{postId}")
  public ResponseEntity<?> sharePost(@PathVariable String postId, Authentication authentication) {
    shareService.sharePost(postId, authentication.getName());
    return ResponseEntity.ok().body("Post shared");
  }

  @GetMapping("/{postId}")
  public ResponseEntity<?> getShares(@PathVariable String postId) {
    List<PostShare> shares = shareService.getSharesByPostId(postId);
    List<String> users = shares.stream().map(PostShare::getUserId).collect(Collectors.toList());
    return ResponseEntity.ok(users);
  }
}

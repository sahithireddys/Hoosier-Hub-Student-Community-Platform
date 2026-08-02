package p566.hoosierhub.server.controller;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import p566.hoosierhub.server.service.auth.UserValidationException;
import p566.hoosierhub.server.service.chat.ChatMessageService;

@RestController
@RequestMapping("/api/chat/events")
public class ChatEventController {
  private final ChatMessageService chatMessageService;

  public ChatEventController(ChatMessageService chatMessageService) {
    this.chatMessageService = chatMessageService;
  }

  @RequestMapping(method = RequestMethod.OPTIONS)
  public ResponseEntity<Void> preflight(@RequestHeader("WebHook-Request-Origin") String origin) {
    return ResponseEntity.ok().header("WebHook-Allowed-Origin", origin).build();
  }

  @PostMapping
  public ResponseEntity<Void> onEvent(HttpServletRequest req, @RequestBody String body) {
    String type = req.getHeader("ce-type");
    String user = req.getHeader("ce-userid");
    try {
      chatMessageService.saveMessage(type, user, body);
    } catch (UserValidationException e) {
      return ResponseEntity.badRequest().build();
    }
    return ResponseEntity.ok().build();
  }

  @GetMapping("/history")
  public ResponseEntity<Object> getHistory(
      @RequestParam String conversationId,
      @RequestParam(defaultValue = "50") int limit,
      Authentication authentication) {
    String username = authentication.getName();
    if (username == null) {
      return ResponseEntity.badRequest().build();
    }
    List<Map<String, String>> history;
    try {
      history = chatMessageService.getHistory(conversationId, limit, username);
    } catch (UserValidationException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
    }
    return ResponseEntity.ok(history);
  }
}

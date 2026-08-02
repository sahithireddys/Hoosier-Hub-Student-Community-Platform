package p566.hoosierhub.server.controller;

import com.azure.messaging.webpubsub.WebPubSubServiceClient;
import com.azure.messaging.webpubsub.models.GetClientAccessTokenOptions;
import com.azure.messaging.webpubsub.models.WebPubSubClientAccessToken;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat/negotiate")
public class ChatNegotiateController {
  private final WebPubSubServiceClient webPubSubServiceClient;

  public ChatNegotiateController(WebPubSubServiceClient webPubSubServiceClient) {
    this.webPubSubServiceClient = webPubSubServiceClient;
  }

  @GetMapping
  public Map<String, String> negotiate(@RequestParam String conversationId, Authentication auth) {
    String username = auth.getName();

    GetClientAccessTokenOptions options =
        new GetClientAccessTokenOptions()
            .setUserId(username)
            .addGroup(conversationId)
            .addRole("webpubsub.joinLeaveGroup." + conversationId)
            .addRole("webpubsub.sendToGroup." + conversationId);
    WebPubSubClientAccessToken token = webPubSubServiceClient.getClientAccessToken(options);

    return Map.of("url", token.getUrl());
  }
}

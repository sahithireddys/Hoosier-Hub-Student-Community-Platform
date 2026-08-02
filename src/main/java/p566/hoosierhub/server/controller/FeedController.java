package p566.hoosierhub.server.controller;

import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import p566.hoosierhub.server.service.feed.FeedService;

@RestController
@RequestMapping("/api/feed")
public class FeedController {
  private final FeedService feedService;

  public FeedController(FeedService feedService) {
    this.feedService = feedService;
  }

  @GetMapping
  public List<Map<String, String>> getFeed(
      @RequestParam(defaultValue = "0", required = false) int page,
      @RequestParam(defaultValue = "10", required = false) int size) {
    return feedService.getPostsFeed(page, size);
  }
}

package p566.hoosierhub.server.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import p566.hoosierhub.server.service.search.SearchService;

@RestController
@RequestMapping("/api/search")
public class SearchController {
  private final SearchService searchService;

  public SearchController(SearchService searchService) {
    this.searchService = searchService;
  }

  @GetMapping("/")
  public ResponseEntity<Object> search(
      @RequestParam(required = false, defaultValue = "") String query) {
    if (query == null || query.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Query is required"));
    }
    Map<String, Map<String, String>> searchResults = searchService.search(query);
    return ResponseEntity.ok().body(searchResults);
  }
}

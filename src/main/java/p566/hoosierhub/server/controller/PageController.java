package p566.hoosierhub.server.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import p566.hoosierhub.server.service.auth.UserValidationException;
import p566.hoosierhub.server.service.page.PageException;
import p566.hoosierhub.server.service.page.PageService;

@RestController
@RequestMapping("/api/page")
public class PageController {
  private final PageService pageService;
  Logger logger = LoggerFactory.getLogger(PageController.class);

  public PageController(PageService pageService) {
    this.pageService = pageService;
  }

  @NonNull
  private ResponseEntity<Map<String, String>> handleInternalServerError(Exception e) {
    logger.error(e.getMessage());
    logger.error(Arrays.toString(e.getStackTrace()));
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Map.of("error", "Internal server error"));
  }

  @PostMapping()
  public ResponseEntity<Map<String, String>> createPage(
      @RequestBody Map<String, String> pageData, Authentication authentication) {
    if (!pageData.containsKey("title") || !pageData.containsKey("description")) {
      return ResponseEntity.badRequest()
          .body(Map.of("error", "Title and description are required"));
    }
    String username = authentication.getName();
    String title = pageData.get("title");
    String description = pageData.get("description");
    try {
      Map<String, String> page = pageService.createPage(title, description, username);
      return ResponseEntity.status(HttpStatus.CREATED).body(page);
    } catch (UserValidationException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      return handleInternalServerError(e);
    }
  }

  @PutMapping("/")
  public ResponseEntity<Map<String, String>> updatePage(
      @RequestBody Map<String, String> pageData, Authentication authentication) {
    if (!pageData.containsKey("title") && !pageData.containsKey("description")) {
      return ResponseEntity.badRequest().body(Map.of("error", "Title or description is required"));
    }
    String username = authentication.getName();
    String title = pageData.get("title");
    String description = pageData.get("description");
    String pageId = pageData.get("pageId");
    if (pageId == null || pageId.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Page ID is required"));
    }
    if ((title == null || title.isEmpty()) && (description == null || description.isEmpty())) {
      return ResponseEntity.badRequest().body(Map.of("error", "Title or description is required"));
    }
    try {
      Map<String, String> page = pageService.updatePage(username, pageId, title, description);
      return ResponseEntity.status(HttpStatus.OK).body(page);
    } catch (PageException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    } catch (UserValidationException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      return handleInternalServerError(e);
    }
  }

  @GetMapping("/")
  public ResponseEntity<Map<String, String>> getPage(@RequestBody Map<String, String> pageData) {
    String pageId = pageData.get("pageId");
    if (pageId == null || pageId.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Page ID is required"));
    }
    try {
      Map<String, String> page = pageService.getPage(pageId);
      return ResponseEntity.status(HttpStatus.OK).body(page);
    } catch (PageException e) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      return handleInternalServerError(e);
    }
  }

  @GetMapping("/my-pages")
  public ResponseEntity<Object> getMyPages(Authentication authentication) {
    String username = authentication.getName();
    try {
      Map<String, List<Map<String, String>>> pages = pageService.getMyPages(username);
      return ResponseEntity.status(HttpStatus.OK).body(pages);
    } catch (UserValidationException e) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", e.getMessage()));
    }
  }

  @PostMapping("/upload-page-picture")
  public ResponseEntity<Map<String, String>> uploadPagePicture(
      @RequestParam("file") MultipartFile file,
      @RequestParam("pageId") String pageId,
      Authentication authentication) {
    if (file == null || file.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "File is required"));
    }
    if (pageId == null || pageId.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Page ID is required"));
    }
    String username = authentication.getName();
    try {
      Map<String, String> page = pageService.addImageToPage(username, pageId, file);
      return ResponseEntity.status(HttpStatus.OK).body(page);
    } catch (Exception e) {
      return handleException(e);
    }
  }

  @DeleteMapping("/")
  public ResponseEntity<Map<String, String>> deletePage(
      @RequestBody Map<String, String> pageData, Authentication authentication) {
    String username = authentication.getName();
    String pageId = pageData.get("pageId");
    if (pageId == null || pageId.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Page ID is required"));
    }
    try {
      Map<String, String> page = pageService.deletePage(username, pageId);
      return ResponseEntity.status(HttpStatus.OK).body(page);
    } catch (Exception e) {
      return handleException(e);
    }
  }

  private ResponseEntity<Map<String, String>> handleException(Exception e) {
    if (e instanceof PageException) {
      return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    } else if (e instanceof UserValidationException) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", e.getMessage()));
    } else {
      return handleInternalServerError(e);
    }
  }
}

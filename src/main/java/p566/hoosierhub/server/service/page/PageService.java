package p566.hoosierhub.server.service.page;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import p566.hoosierhub.server.model.Page;
import p566.hoosierhub.server.model.User;
import p566.hoosierhub.server.repository.PageRepository;
import p566.hoosierhub.server.repository.UserRepository;
import p566.hoosierhub.server.service.auth.UserValidationException;
import p566.hoosierhub.server.service.media.MediaService;

@Service
public class PageService {
  private final UserRepository userRepository;
  private final PageRepository pageRepository;
  private final MediaService mediaService;

  public PageService(
      UserRepository userRepository, PageRepository pageRepository, MediaService mediaService) {
    this.userRepository = userRepository;
    this.pageRepository = pageRepository;
    this.mediaService = mediaService;
  }

  public Map<String, String> createPage(String title, String description, String username)
      throws UserValidationException {
    Optional<User> user = userRepository.findByUsername(username);
    if (user.isEmpty()) {
      throw new UserValidationException("User not found");
    }
    User foundUser = user.get();
    Page page = new Page(title, description, foundUser);
    pageRepository.save(page);
    return Map.of("message", "Page created successfully", "pageId", page.getPageId());
  }

  public Map<String, String> addImageToPage(String username, String pageId, MultipartFile image)
      throws UserValidationException, PageException, IOException {
    Page foundPage =
        getPage(username, pageId, "User does not have permission to add image to this page");
    String imageBlobRef = mediaService.uploadMedia(pageId, image, "pageImages");
    foundPage.setPagePictureBlobRef(imageBlobRef);
    pageRepository.save(foundPage);
    return Map.of("message", "Image added successfully", "pageId", foundPage.getPageId());
  }

  public Map<String, String> updatePage(
      String username, String pageId, String title, String description)
      throws UserValidationException, PageException {
    Page foundPage = getPage(username, pageId, "User does not have permission to update this page");
    if (title != null && !title.isEmpty()) {
      foundPage.setTitle(title);
    }
    if (description != null && !description.isEmpty()) {
      foundPage.setDescription(description);
    }
    pageRepository.save(foundPage);
    return Map.of("message", "Page updated successfully", "pageId", foundPage.getPageId());
  }

  public Map<String, String> deletePage(String username, String pageId)
      throws UserValidationException, PageException {
    Page foundPage = getPage(username, pageId, "User does not have permission to delete this page");
    pageRepository.delete(foundPage);
    return Map.of("message", "Page deleted successfully");
  }

  private Page getPage(String username, String pageId, String message)
      throws UserValidationException, PageException {
    Optional<User> user = userRepository.findByUsername(username);
    if (user.isEmpty()) {
      throw new UserValidationException("User not found");
    }
    User foundUser = user.get();
    Page foundPage = getPageFromDB(pageId);
    if (!foundPage.getUser().getUserId().equals(foundUser.getUserId())) {
      throw new UserValidationException(message);
    }
    return foundPage;
  }

  public Map<String, String> getPage(String pageId) throws PageException {
    Page foundPage = getPageFromDB(pageId);
    return getPageMap(foundPage);
  }

  private Map<String, String> getPageMap(Page foundPage) {
    return Map.of(
        "pageId",
        foundPage.getPageId(),
        "title",
        foundPage.getTitle(),
        "description",
        foundPage.getDescription(),
        "pageImageURL",
        foundPage.getPagePictureBlobRef() == null
            ? ""
            : mediaService.getMediaURL(foundPage.getPagePictureBlobRef()));
  }

  private Page getPageFromDB(String pageId) throws PageException {
    Optional<Page> page = pageRepository.findById(pageId);
    if (page.isEmpty()) {
      throw new PageException("Page not found");
    }
    return page.get();
  }

  public Map<String, List<Map<String, String>>> getMyPages(String username)
      throws UserValidationException {
    Optional<User> user = userRepository.findByUsername(username);
    if (user.isEmpty()) {
      throw new UserValidationException("User not found");
    }
    User foundUser = user.get();
    List<Page> pagesByUser = pageRepository.findPagesByUser(foundUser);
    if (pagesByUser.isEmpty()) {
      throw new UserValidationException("No pages found for this user");
    }
    List<Map<String, String>> pageData = pagesByUser.stream().map(this::getPageMap).toList();
    return Map.of("pages", pageData);
  }
}

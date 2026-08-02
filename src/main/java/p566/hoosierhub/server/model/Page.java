package p566.hoosierhub.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pages")
public class Page {
  @DBRef private final User user;
  private String title;
  private String description;
  private String pagePictureBlobRef;
  @Id private String pageId;

  public Page(String title, String description, User user) {
    this.title = title;
    this.description = description;
    this.user = user;
  }

  public String getPageId() {
    return pageId;
  }

  public void setPageId(String pageId) {
    this.pageId = pageId;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public User getUser() {
    return user;
  }

  public String getPagePictureBlobRef() {
    return pagePictureBlobRef;
  }

  public void setPagePictureBlobRef(String pagePictureBlobRef) {
    this.pagePictureBlobRef = pagePictureBlobRef;
  }
}

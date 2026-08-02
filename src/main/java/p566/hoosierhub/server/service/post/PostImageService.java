package p566.hoosierhub.server.service.post;

import com.azure.storage.blob.BlobContainerClient;
import java.io.IOException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import p566.hoosierhub.server.service.media.MediaService;

@Service
public class PostImageService {
  private final MediaService mediaService;
  BlobContainerClient blobContainerClient;

  public PostImageService(BlobContainerClient blobContainerClient, MediaService mediaService) {
    this.blobContainerClient = blobContainerClient;
    this.mediaService = mediaService;
  }

  public String uploadPostImage(String postId, MultipartFile image) throws IOException {
    return mediaService.uploadMedia(postId, image, "posts");
  }

  public String getPostImageURL(String postImageBlobRef) {
    return mediaService.getMediaURL(postImageBlobRef);
  }

  public void deletePostImage(String postImageBlobRef) {
    mediaService.deleteMedia(postImageBlobRef);
  }
}

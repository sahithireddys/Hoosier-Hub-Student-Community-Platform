package p566.hoosierhub.server.service.profile;

import java.io.IOException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import p566.hoosierhub.server.service.media.MediaService;

@Service
public class ProfilePictureService {
  private final MediaService mediaService;

  public ProfilePictureService(MediaService mediaService) {
    this.mediaService = mediaService;
  }

  public String uploadProfilePicture(String username, MultipartFile file)
      throws IOException, IllegalArgumentException {
    return mediaService.uploadMedia(username, file, "profilePictures");
  }

  public String getProfilePictureURL(String profilePictureBlobRef) {
    return mediaService.getMediaURL(profilePictureBlobRef);
  }

  public void deleteProfilePicture(String profilePictureBlobRef) {
    mediaService.deleteMedia(profilePictureBlobRef);
  }
}

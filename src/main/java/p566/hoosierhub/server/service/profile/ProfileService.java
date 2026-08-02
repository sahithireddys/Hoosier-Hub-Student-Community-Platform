package p566.hoosierhub.server.service.profile;

import java.io.IOException;
import java.util.Map;
import java.util.Objects;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import p566.hoosierhub.server.model.Profile;
import p566.hoosierhub.server.repository.ProfileRepository;

@Service
public class ProfileService {
  private final ProfileRepository profileRepository;
  private final ProfilePictureService profilePictureService;

  public ProfileService(
      ProfileRepository profileRepository, ProfilePictureService profilePictureService) {
    this.profileRepository = profileRepository;
    this.profilePictureService = profilePictureService;
  }

  @NonNull
  public Profile getProfile(String id) throws ProfileNotFoundException {
    return profileRepository
        .findById(id)
        .orElseThrow(() -> new ProfileNotFoundException("Profile not found with id: " + id));
  }

  public void createProfile(Profile profile) {
    profileRepository.save(profile);
  }

  public void updateProfile(String profileID, Map<String, String> updates)
      throws ProfileNotFoundException {
    Profile profile = getProfile(profileID);
    if (updates == null || updates.isEmpty()) {
      throw new IllegalArgumentException("Updates cannot be null or empty");
    }
    if (updates.containsKey("bio")) {
      updateBio(profile, updates.get("bio"));
    }
    if (updates.containsKey("gender")) {
      updateGender(profile, updates.get("gender"));
    }
    if (updates.containsKey("dateOfBirth")) {
      updateDateOfBirth(profile, updates.get("dateOfBirth"));
    }
    if (updates.containsKey("campus")) {
      updateCampus(profile, updates.get("campus"));
    }
    if (updates.containsKey("emailPubliclyVisible")) {
      updateEmailVisibility(profile, Boolean.parseBoolean(updates.get("emailPubliclyVisible")));
    }
    profileRepository.save(profile);
  }

  public void updateGender(Profile profile, String gender) {
    profile.setGender(gender);
    profileRepository.save(profile);
  }

  public void updateDateOfBirth(Profile profile, String dateOfBirth) {
    if (dateOfBirth == null || dateOfBirth.isEmpty()) {
      throw new IllegalArgumentException("Date of birth cannot be null or empty");
    }
    if (!dateOfBirth.matches("\\d{2}-\\d{2}-\\d{4}")) {
      throw new IllegalArgumentException("Date of birth must be in the format dd-MM-yyyy");
    }
    profile.setDateOfBirth(dateOfBirth);
    profileRepository.save(profile);
  }

  public void updateCampus(Profile profile, String campus) {
    if (campus == null || campus.isEmpty()) {
      throw new IllegalArgumentException("Campus cannot be null or empty");
    }
    if (campus.length() > 100) {
      throw new IllegalArgumentException("Campus cannot exceed 100 characters");
    }
    profile.setCampus(campus);
    profileRepository.save(profile);
  }

  public void updateBio(Profile profile, String bio) {
    if (bio == null || bio.isEmpty()) {
      throw new IllegalArgumentException("Bio cannot be null or empty");
    }
    if (bio.length() > 160) {
      throw new IllegalArgumentException("Bio cannot exceed 160 characters");
    }
    if (!bio.matches("[a-zA-Z0-9\\s.,!?'-]*")) {
      throw new IllegalArgumentException("Bio contains invalid characters");
    }
    if (bio.equals(profile.getBio())) {
      throw new IllegalArgumentException("Bio is the same as the current one");
    }
    if (bio.equals(profile.getUser().getUsername())) {
      throw new IllegalArgumentException("Bio cannot be the same as the username");
    }
    if (bio.equals(profile.getUser().getEmail())) {
      throw new IllegalArgumentException("Bio cannot be the same as the email");
    }
    profile.setBio(bio);
    profileRepository.save(profile);
  }

  public void updateEmailVisibility(Profile profile, boolean isPublic) {
    profile.setEmailPubliclyVisible(isPublic);
    profileRepository.save(profile);
  }

  public boolean uploadProfilePicture(String username, MultipartFile file)
      throws IOException, ProfileNotFoundException {
    if (file == null || file.isEmpty()) {
      throw new IllegalArgumentException("File is required");
    }
    if (username == null || username.isEmpty()) {
      throw new IllegalArgumentException("Username is required. Ensure you are logged in.");
    }
    if (file.getSize() > 5 * 1024 * 1024) { // 5 MB limit
      throw new IllegalArgumentException("File size exceeds the limit of 5 MB");
    }
    if (!Objects.requireNonNull(file.getContentType()).startsWith("image/")) {
      throw new IllegalArgumentException("File must be an image");
    }
    if (file.getOriginalFilename() == null || file.getOriginalFilename().isEmpty()) {
      throw new IllegalArgumentException("File name cannot be empty");
    }
    if (!file.getOriginalFilename().matches("^[\\w.-]+\\.(jpg|jpeg|png)$")) {
      throw new IllegalArgumentException("Invalid file name or format");
    }
    if (file.getOriginalFilename().length() > 255) {
      throw new IllegalArgumentException("File name exceeds the limit of 255 characters");
    }
    if (file.getSize() == 0) {
      throw new IllegalArgumentException("File is empty");
    }

    String profilePictureBlobRef = profilePictureService.uploadProfilePicture(username, file);
    Profile profile = getProfile(username);
    profile.setProfilePictureBlobRef(profilePictureBlobRef);
    profileRepository.save(profile);
    return true;
  }

  public String getProfilePictureURL(String userName) throws ProfileNotFoundException {
    Profile profile = getProfile(userName);
    String profilePictureBlobRef = profile.getProfilePictureBlobRef();
    if (profilePictureBlobRef == null || profilePictureBlobRef.isEmpty()) {
      throw new ProfileNotFoundException("Profile picture not found");
    }
    return profilePictureService.getProfilePictureURL(profilePictureBlobRef);
  }

  public void deleteProfilePicture(String username) throws ProfileNotFoundException {
    Profile profile = getProfile(username);
    String profilePictureBlobRef = profile.getProfilePictureBlobRef();
    if (profilePictureBlobRef == null || profilePictureBlobRef.isEmpty()) {
      throw new IllegalArgumentException("Profile picture not found");
    }
    profilePictureService.deleteProfilePicture(profilePictureBlobRef);
    profile.setProfilePictureBlobRef(null);
    profileRepository.save(profile);
  }
}

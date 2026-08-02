package p566.hoosierhub.server.controller;

import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import p566.hoosierhub.server.model.Profile;
import p566.hoosierhub.server.service.profile.ProfileNotFoundException;
import p566.hoosierhub.server.service.profile.ProfileService;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
  private final ProfileService profileService;

  public ProfileController(ProfileService profileService) {
    this.profileService = profileService;
  }

  @GetMapping("/{userName}")
  public ResponseEntity<Map<String, String>> getProfile(@PathVariable String userName) {
    if (userName == null || userName.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
    }
    try {
      Profile profile = profileService.getProfile(userName);
      String userId = profile.getUser().getUserId();
      String bio = java.util.Objects.toString(profile.getBio(), "");
      String dateOfBirth = java.util.Objects.toString(profile.getDateOfBirth(), "");
      String gender = java.util.Objects.toString(profile.getGender(), "");
      String campus = java.util.Objects.toString(profile.getCampus(), "");
      String profilePictureBlobRef =
          java.util.Objects.toString(profile.getProfilePictureBlobRef(), "");
      String emailPubliclyVisible = String.valueOf(profile.isEmailPubliclyVisible());

      return ResponseEntity.ok()
          .body(
              Map.of(
                  "userId",
                  userId,
                  "bio",
                  bio,
                  "dateOfBirth",
                  dateOfBirth,
                  "gender",
                  gender,
                  "campus",
                  campus,
                  "profilePictureBlobRef",
                  profilePictureBlobRef,
                  "emailPubliclyVisible",
                  emailPubliclyVisible));
    } catch (ProfileNotFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("error", "Profile not found for user ID: " + userName));
    }
  }

  @PutMapping("/{userId}")
  public ResponseEntity<Map<String, String>> updateProfile(
      @PathVariable String userId, @RequestBody Map<String, String> payload) {
    if (userId == null || userId.isEmpty()) {
      return ResponseEntity.badRequest().body(null);
    }
    try {
      Map<String, String> updates =
          Map.of(
              "bio",
              payload.get("bio"),
              "dateOfBirth",
              payload.get("dateOfBirth"),
              "gender",
              payload.get("gender"),
              "campus",
              payload.get("campus"),
              "emailPubliclyVisible",
              payload.get("emailPubliclyVisible"));
      profileService.updateProfile(userId, updates);
      return ResponseEntity.ok().body(Map.of("message", "Profile updated successfully"));
    } catch (ProfileNotFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("error", "Profile not found for user ID: " + userId));
    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(Map.of("error", "Invalid updates: " + e.getMessage()));
    }
  }

  @PostMapping("/upload-profile-picture")
  public ResponseEntity<Map<String, String>> uploadProfilePicture(
      @RequestParam("file") MultipartFile file, Authentication authentication) {
    if (file == null || file.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "File is required"));
    }
    if (authentication == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "User is not authenticated"));
    }
    try {
      String username = authentication.getName();
      boolean profilePictureUploaded = profileService.uploadProfilePicture(username, file);
      if (profilePictureUploaded)
        return ResponseEntity.ok().body(Map.of("message", "Profile picture uploaded successfully"));
    } catch (Exception e) {
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
          .body(Map.of("error", "Failed to upload profile picture: " + e.getMessage()));
    }
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(Map.of("error", "Failed to upload profile picture"));
  }

  @GetMapping("/{userName}/profile-picture")
  public ResponseEntity<Map<String, String>> getProfilePicture(@PathVariable String userName) {
    if (userName == null || userName.isEmpty()) {
      return ResponseEntity.badRequest().body(Map.of("error", "Username is required"));
    }
    try {
      String profilePictureUrl = profileService.getProfilePictureURL(userName);
      if (profilePictureUrl == null || profilePictureUrl.isEmpty()) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("error", "Profile picture not found for user ID: " + userName));
      }
      return ResponseEntity.ok().body(Map.of("profilePictureUrl", profilePictureUrl));
    } catch (ProfileNotFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("error", "Profile picture not found for user ID: " + userName));
    }
  }

  @DeleteMapping("/delete-profile-picture")
  public ResponseEntity<Map<String, String>> deleteProfilePicture(Authentication authentication) {
    if (authentication == null) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
          .body(Map.of("error", "User is not authenticated"));
    }
    String username = authentication.getName();
    try {

      profileService.deleteProfilePicture(username);
      return ResponseEntity.ok().body(Map.of("message", "Profile picture deleted successfully"));
    } catch (ProfileNotFoundException e) {
      return ResponseEntity.status(HttpStatus.NOT_FOUND)
          .body(Map.of("error", "Profile not found for user ID: " + username));
    }
  }
}

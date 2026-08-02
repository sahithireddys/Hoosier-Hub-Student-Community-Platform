package p566.hoosierhub.server.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "profiles")
public class Profile {
  @Id private String id;

  @DBRef private User user;

  private String bio;
  private String dateOfBirth;
  private String gender;
  private String campus;
  private String profilePictureBlobRef;
  private boolean emailPubliclyVisible;

  public Profile(User user) {
    this.user = user;
    this.id = user.getUsername();
  }

  public Profile() {}

  public User getUser() {
    return user;
  }

  public void setUser(User user) {
    this.user = user;
    if (user != null) {
      this.id = user.getUsername();
    }
  }

  public String getBio() {
    return bio;
  }

  public void setBio(String bio) {
    this.bio = bio;
  }

  public String getDateOfBirth() {
    return dateOfBirth;
  }

  public void setDateOfBirth(String dateOfBirth) {
    this.dateOfBirth = dateOfBirth;
  }

  public String getGender() {
    return gender;
  }

  public void setGender(String gender) {
    this.gender = gender;
  }

  public String getCampus() {
    return campus;
  }

  public void setCampus(String campus) {
    this.campus = campus;
  }

  public String getProfilePictureBlobRef() {
    return profilePictureBlobRef;
  }

  public void setProfilePictureBlobRef(String profilePictureBlobRef) {
    this.profilePictureBlobRef = profilePictureBlobRef;
  }

  public boolean isEmailPubliclyVisible() {
    return emailPubliclyVisible;
  }

  public void setEmailPubliclyVisible(boolean emailPubliclyVisible) {
    this.emailPubliclyVisible = emailPubliclyVisible;
  }
}

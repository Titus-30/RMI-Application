package model;

import java.io.Serializable;

/**
 * Mirror of Server UserProfile entity.
 * @author PC
 */
public class UserProfile implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Integer profileId;
    private String bio;
    private String profilePictureUrl;
    private String socialLink;
    private User user;
    
    public UserProfile() {
    }

    public UserProfile(Integer profileId, String bio, String profilePictureUrl, String socialLink) {
        this.profileId = profileId;
        this.bio = bio;
        this.profilePictureUrl = profilePictureUrl;
        this.socialLink = socialLink;
    }

    public Integer getProfileId() {
        return profileId;
    }

    public void setProfileId(Integer profileId) {
        this.profileId = profileId;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }

    public String getProfilePictureUrl() {
        return profilePictureUrl;
    }

    public void setProfilePictureUrl(String profilePictureUrl) {
        this.profilePictureUrl = profilePictureUrl;
    }

    public String getSocialLink() {
        return socialLink;
    }

    public void setSocialLink(String socialLink) {
        this.socialLink = socialLink;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}

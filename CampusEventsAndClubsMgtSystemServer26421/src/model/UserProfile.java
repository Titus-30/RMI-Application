package model;

import java.io.Serializable;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToOne;
import javax.persistence.Table;

/**
 * Represents a user's extended profile (OneToOne relationship example).
 * @author PC
 */
@Entity
@Table(name = "user_profile")
public class UserProfile implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profile_id")
    private Integer profileId;
    
    private String bio;
    
    @Column(name = "profile_picture_url")
    private String profilePictureUrl;
    
    @Column(name = "social_link")
    private String socialLink;
    
    @OneToOne(mappedBy = "userProfile")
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

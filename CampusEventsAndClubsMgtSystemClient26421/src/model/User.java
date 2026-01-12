package model;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 *
 * @author PC
 */
public class User implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Integer userId;
    private String fullName;
    private String email;
    private String phoneNumber;
    private String password;
    private String role; // Student, Organizer, Admin
    private String studentId;
    private Date registrationDate;
    private String status; // Active, Inactive
    private UserProfile userProfile;
    private List<Event> favoriteEvents;
    
    public User() {
    }
    
    public User(Integer userId, String fullName, String email, String phoneNumber, 
                String password, String role, String studentId, Date registrationDate, String status) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.role = role;
        this.studentId = studentId;
        this.registrationDate = registrationDate;
        this.status = status;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public Date getRegistrationDate() {
        return registrationDate;
    }
    
    public void setRegistrationDate(Date registrationDate) {
        this.registrationDate = registrationDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public UserProfile getUserProfile() {
        return userProfile;
    }

    public void setUserProfile(UserProfile userProfile) {
        this.userProfile = userProfile;
    }

    public List<Event> getFavoriteEvents() {
        return favoriteEvents;
    }

    public void setFavoriteEvents(List<Event> favoriteEvents) {
        this.favoriteEvents = favoriteEvents;
    }

    @Override
    public String toString() {
        return fullName; 
    }
}

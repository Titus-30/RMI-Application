package model;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author PC
 */
public class Membership implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Integer membershipId;
    private User user;
    private Club club;
    private Date joinDate;
    private String status; // Active, Left
    private String role; // Member, Leader, Vice-Leader
    
    public Membership() {
    }
    
    public Membership(Integer membershipId, User user, Club club,
                      Date joinDate, String status, String role) {
        this.membershipId = membershipId;
        this.user = user;
        this.club = club;
        this.joinDate = joinDate;
        this.status = status;
        this.role = role;
    }
    
    public Integer getMembershipId() {
        return membershipId;
    }
    
    public void setMembershipId(Integer membershipId) {
        this.membershipId = membershipId;
    }
    
    public User getUser() {
        return user;
    }
    
    public void setUser(User user) {
        this.user = user;
    }
    
    public Club getClub() {
        return club;
    }
    
    public void setClub(Club club) {
        this.club = club;
    }
    
    public Date getJoinDate() {
        return joinDate;
    }
    
    public void setJoinDate(Date joinDate) {
        this.joinDate = joinDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
}

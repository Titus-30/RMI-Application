package model;

import java.io.Serializable;
import java.util.Date;

/**
 *
 * @author PC
 */
public class Club implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    private Integer clubId;
    private String clubName;
    private String description;
    private String category;
    private User createdBy;
    private String approvalStatus; // Pending, Approved, Rejected
    private Date createdDate;
    private Integer memberLimit;
    
    public Club() {
    }
    
    public Club(Integer clubId, String clubName, String description, String category,
                User createdBy, String approvalStatus, Date createdDate, Integer memberLimit) {
        this.clubId = clubId;
        this.clubName = clubName;
        this.description = description;
        this.category = category;
        this.createdBy = createdBy;
        this.approvalStatus = approvalStatus;
        this.createdDate = createdDate;
        this.memberLimit = memberLimit;
    }
    
    public Integer getClubId() {
        return clubId;
    }
    
    public void setClubId(Integer clubId) {
        this.clubId = clubId;
    }
    
    public String getClubName() {
        return clubName;
    }
    
    public void setClubName(String clubName) {
        this.clubName = clubName;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public User getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getApprovalStatus() {
        return approvalStatus;
    }
    
    public void setApprovalStatus(String approvalStatus) {
        this.approvalStatus = approvalStatus;
    }
    
    public Date getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }
    
    public Integer getMemberLimit() {
        return memberLimit;
    }
    
    public void setMemberLimit(Integer memberLimit) {
        this.memberLimit = memberLimit;
    }
    
    @Override
    public String toString() {
        return clubName;
    }
}

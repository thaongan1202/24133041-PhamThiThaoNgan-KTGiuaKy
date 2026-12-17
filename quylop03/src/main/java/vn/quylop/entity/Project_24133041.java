package vn.quylop.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "Project")
@Table(name = "project")
public class Project_24133041 {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String name;
    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category_24133041 category;
    @ManyToOne(optional = false)
    @JoinColumn(name = "owner_id")
    private Member_24133041 owner;
    @ManyToOne
    @JoinColumn(name="campaign_id")
    private Campaign_24133041 campaign;
    public Campaign_24133041 getCampaign() { return campaign; }
    public void setCampaign(Campaign_24133041 value) { campaign = value; }
    private String direction;
    private long amount;
    private LocalDate eventDate;
    private String description;
    private String proof;
    private String status;
    private String reason;
    @ManyToOne(optional = true)
    @JoinColumn(name = "reviewer_id")
    private Member_24133041 reviewer;
    private LocalDateTime reviewedAt;
    @Version
    private Long version;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String value) { code = value; }
    public String getName() { return name; }
    public void setName(String value) { name = value; }
    public Category_24133041 getCategory() { return category; }
    public void setCategory(Category_24133041 value) { category = value; }
    public Member_24133041 getOwner() { return owner; }
    public void setOwner(Member_24133041 value) { owner = value; }
    public String getDirection() { return direction; }
    public void setDirection(String value) { direction = value; }
    public long getAmount() { return amount; }
    public void setAmount(long value) { amount = value; }
    public LocalDate getEventDate() { return eventDate; }
    public void setEventDate(LocalDate value) { eventDate = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
    public String getProof() { return proof; }
    public void setProof(String value) { proof = value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { status = value; }
    public String getReason() { return reason; }
    public void setReason(String value) { reason = value; }
    public Member_24133041 getReviewer() { return reviewer; }
    public void setReviewer(Member_24133041 value) { reviewer = value; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime value) { reviewedAt = value; }
    public Long getVersion() { return version; }
}

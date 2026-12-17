package vn.quylop.entity;

import jakarta.persistence.*;

@Entity(name = "Category")
@Table(name = "category")
public class Category_24133041 {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String name;
    private String description;
    @ManyToOne(optional = false)
    @JoinColumn(name = "proposer_id")
    private Member_24133041 proposer;
    private String status;
    private String reason;
    @Version
    private Long version;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String value) { code = value; }
    public String getName() { return name; }
    public void setName(String value) { name = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
    public Member_24133041 getProposer() { return proposer; }
    public void setProposer(Member_24133041 value) { proposer = value; }
    public String getStatus() { return status; }
    public void setStatus(String value) { status = value; }
    public String getReason() { return reason; }
    public void setReason(String value) { reason = value; }
    public Long getVersion() { return version; }
}

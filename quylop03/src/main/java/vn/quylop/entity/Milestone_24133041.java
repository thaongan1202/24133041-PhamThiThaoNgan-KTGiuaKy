package vn.quylop.entity;

import jakarta.persistence.*;

@Entity(name="Milestone")
@Table(name="fund_milestone")
public class Milestone_24133041 {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="campaign_id")
    private Campaign_24133041 campaign;
    private long thresholdAmount;
    private String purpose;

    protected Milestone_24133041() {}
    Milestone_24133041(Campaign_24133041 campaign, long amount, String purpose) {
        this.campaign = campaign;
        this.thresholdAmount = amount;
        this.purpose = purpose;
    }
    public long getThresholdAmount() { return thresholdAmount; }
    public String getPurpose() { return purpose; }
}

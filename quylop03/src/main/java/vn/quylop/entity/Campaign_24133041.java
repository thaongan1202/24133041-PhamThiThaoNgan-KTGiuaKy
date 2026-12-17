package vn.quylop.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.*;

@Entity(name = "Campaign")
@Table(name = "fund_campaign")
public class Campaign_24133041 {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    private LocalDate startsOn;
    private LocalDate endsOn;
    @ManyToOne(optional=false)
    @JoinColumn(name="organizer_id")
    private Member_24133041 organizer;

    @OneToMany(mappedBy="campaign", cascade=CascadeType.PERSIST)
    @OrderBy("thresholdAmount asc")
    private List<Milestone_24133041> milestones = new ArrayList<>();

    protected Campaign_24133041() {}
    public Campaign_24133041(String title, LocalDate start, LocalDate end, Member_24133041 actor) {
        this.title = title;
        this.startsOn = start;
        this.endsOn = end;
        this.organizer = actor;
    }

    public void addMilestone(long threshold, String purpose) {
        milestones.add(new Milestone_24133041(this, threshold, purpose));
    }

    public boolean includes(LocalDate day) {
        return !day.isBefore(startsOn) && !day.isAfter(endsOn);
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public LocalDate getStartsOn() { return startsOn; }
    public LocalDate getEndsOn() { return endsOn; }
    public List<Milestone_24133041> getMilestones() { return Collections.unmodifiableList(milestones); }
}

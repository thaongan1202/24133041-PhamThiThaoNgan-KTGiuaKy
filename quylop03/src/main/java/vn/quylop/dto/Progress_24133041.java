package vn.quylop.dto;

import vn.quylop.entity.*;

public class Progress_24133041 {
    private final Campaign_24133041 campaign;
    private final long income, expense, contributors;
    private final long goal;
    private final Milestone_24133041 next;

    public Progress_24133041(Campaign_24133041 campaign, long income, long expense, long contributors) {
        this.campaign = campaign;
        this.income = income;
        this.expense = expense;
        this.contributors = contributors;
        var steps = campaign.getMilestones();
        goal = steps.get(steps.size()-1).getThresholdAmount();
        next = steps.stream().filter(step -> step.getThresholdAmount() > income).findFirst().orElse(null);
    }
    public Campaign_24133041 getCampaign() { return campaign; }
    public long getIncome() { return income; }
    public long getExpense() { return expense; }
    public long getContributors() { return contributors; }
    public long getBalance() { return income - expense; }
    public long getGoal() { return goal; }
    public long getMissing() { return next == null ? 0 : next.getThresholdAmount() - income; }
    public int getPercent() { return income >= goal ? 100 : (int)(income * 100 / goal); }
    public Milestone_24133041 getNext() { return next; }
}

package vn.quylop.dto;

import java.util.List;
import vn.quylop.entity.Project_24133041;

public class Summary_24133041 {
    private final List<Project_24133041> tasks;
    private long income, expense;
    private int pending, approved, rejected;

    public Summary_24133041(List<Project_24133041> tasks) {
        this.tasks = tasks;
        for (var p : tasks) {
            switch (p.getStatus()) {
                case "PENDING" -> pending++;
                case "REJECTED" -> rejected++;
                case "APPROVED" -> {
                    approved++;
                    if (p.getDirection().equals("THU")) income += p.getAmount();
                    else expense += p.getAmount();
                }
            }
        }
    }
    public List<Project_24133041> getTasks() { return tasks; }
    public long getIncome() { return income; }
    public long getExpense() { return expense; }
    public long getBalance() { return income - expense; }
    public int getPending() { return pending; }
    public int getApproved() { return approved; }
    public int getRejected() { return rejected; }
}

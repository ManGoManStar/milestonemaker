package com.mango.milestone.model;

import java.util.ArrayList;
import java.util.List;

public class Milestone {
    private String id;
    private String title;
    private String description;
    private String category;
    private String startDate;
    private String targetDate;
    private MilestoneStatus status;
    private List<Task> tasks = new ArrayList<>();

    public Milestone() {
        this.status = MilestoneStatus.TODO;
    }

    public Milestone(String id, String title, String description, String category, String startDate, String targetDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.category = category;
        this.startDate = startDate;
        this.targetDate = targetDate;
        this.status = MilestoneStatus.TODO;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStartDate() { return startDate; }
    public void setStartDate(String startDate) { this.startDate = startDate; }

    public String getTargetDate() { return targetDate; }
    public void setTargetDate(String targetDate) { this.targetDate = targetDate; }

    public MilestoneStatus getStatus() { return status; }
    public void setStatus(MilestoneStatus status) { this.status = status; }

    public List<Task> getTasks() { return tasks; }
    public void setTasks(List<Task> tasks) { this.tasks = tasks; }
}

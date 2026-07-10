package com.enterprise.workflow.dto;

import java.util.List;

public class AnalyticsSummary {
    private long totalJobs;
    private long openJobs;
    private long closedJobs;
    private long totalApplications;
    private long pendingReviews;
    private long approved;
    private long rejected;
    private long interviews;
    private double avgCandidateScore;
    private double avgMatchScore;
    private double avgHiringTimeDays;
    private List<String> topSkills;

    public AnalyticsSummary() {}

    public long getTotalJobs() { return totalJobs; }
    public void setTotalJobs(long totalJobs) { this.totalJobs = totalJobs; }

    public long getOpenJobs() { return openJobs; }
    public void setOpenJobs(long openJobs) { this.openJobs = openJobs; }

    public long getClosedJobs() { return closedJobs; }
    public void setClosedJobs(long closedJobs) { this.closedJobs = closedJobs; }

    public long getTotalApplications() { return totalApplications; }
    public void setTotalApplications(long totalApplications) { this.totalApplications = totalApplications; }

    public long getPendingReviews() { return pendingReviews; }
    public void setPendingReviews(long pendingReviews) { this.pendingReviews = pendingReviews; }

    public long getApproved() { return approved; }
    public void setApproved(long approved) { this.approved = approved; }

    public long getRejected() { return rejected; }
    public void setRejected(long rejected) { this.rejected = rejected; }

    public long getInterviews() { return interviews; }
    public void setInterviews(long interviews) { this.interviews = interviews; }

    public double getAvgCandidateScore() { return avgCandidateScore; }
    public void setAvgCandidateScore(double avgCandidateScore) { this.avgCandidateScore = avgCandidateScore; }

    public double getAvgMatchScore() { return avgMatchScore; }
    public void setAvgMatchScore(double avgMatchScore) { this.avgMatchScore = avgMatchScore; }

    public double getAvgHiringTimeDays() { return avgHiringTimeDays; }
    public void setAvgHiringTimeDays(double avgHiringTimeDays) { this.avgHiringTimeDays = avgHiringTimeDays; }

    public List<String> getTopSkills() { return topSkills; }
    public void setTopSkills(List<String> topSkills) { this.topSkills = topSkills; }
}

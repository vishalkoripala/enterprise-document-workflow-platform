package com.enterprise.workflow.dto;

import java.util.List;
import java.util.Map;

public class ChartDataResponse {
    private List<Map<String, Object>> appsPerJob;
    private List<Map<String, Object>> candidateScoreDist;
    private List<Map<String, Object>> recruiterPerformance;
    private List<Map<String, Object>> hiringFunnel;
    private List<Map<String, Object>> jobStatusDist;

    public ChartDataResponse() {}

    public List<Map<String, Object>> getAppsPerJob() { return appsPerJob; }
    public void setAppsPerJob(List<Map<String, Object>> appsPerJob) { this.appsPerJob = appsPerJob; }

    public List<Map<String, Object>> getCandidateScoreDist() { return candidateScoreDist; }
    public void setCandidateScoreDist(List<Map<String, Object>> candidateScoreDist) { this.candidateScoreDist = candidateScoreDist; }

    public List<Map<String, Object>> getRecruiterPerformance() { return recruiterPerformance; }
    public void setRecruiterPerformance(List<Map<String, Object>> recruiterPerformance) { this.recruiterPerformance = recruiterPerformance; }

    public List<Map<String, Object>> getHiringFunnel() { return hiringFunnel; }
    public void setHiringFunnel(List<Map<String, Object>> hiringFunnel) { this.hiringFunnel = hiringFunnel; }

    public List<Map<String, Object>> getJobStatusDist() { return jobStatusDist; }
    public void setJobStatusDist(List<Map<String, Object>> jobStatusDist) { this.jobStatusDist = jobStatusDist; }
}

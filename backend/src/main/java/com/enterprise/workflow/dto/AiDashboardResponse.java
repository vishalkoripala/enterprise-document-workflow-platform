package com.enterprise.workflow.dto;

import java.util.List;
import java.util.Map;

public class AiDashboardResponse {
    private List<Map<String, Object>> candidateScores;
    private List<Map<String, Object>> skillDistribution;
    private Map<String, Object> resumeSummary;
    private List<Map<String, Object>> processingResults;

    public AiDashboardResponse() {}

    public List<Map<String, Object>> getCandidateScores() {
        return candidateScores;
    }

    public void setCandidateScores(List<Map<String, Object>> candidateScores) {
        this.candidateScores = candidateScores;
    }

    public List<Map<String, Object>> getSkillDistribution() {
        return skillDistribution;
    }

    public void setSkillDistribution(List<Map<String, Object>> skillDistribution) {
        this.skillDistribution = skillDistribution;
    }

    public Map<String, Object> getResumeSummary() {
        return resumeSummary;
    }

    public void setResumeSummary(Map<String, Object> resumeSummary) {
        this.resumeSummary = resumeSummary;
    }

    public List<Map<String, Object>> getProcessingResults() {
        return processingResults;
    }

    public void setProcessingResults(List<Map<String, Object>> processingResults) {
        this.processingResults = processingResults;
    }
}

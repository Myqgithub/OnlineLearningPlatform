package com.example.onlinelearning.dto.response;

import com.example.onlinelearning.entity.LearningResource;

import java.util.List;

public class RecommendResourceItem {
    private LearningResource resource;
    private Double cfScore;
    private Double portraitSim;
    private Double finalScore;
    private String reason;
    private List<RecommendReasonItem> reasons;

    public LearningResource getResource() {
        return resource;
    }

    public void setResource(LearningResource resource) {
        this.resource = resource;
    }

    public Double getCfScore() {
        return cfScore;
    }

    public void setCfScore(Double cfScore) {
        this.cfScore = cfScore;
    }

    public Double getPortraitSim() {
        return portraitSim;
    }

    public void setPortraitSim(Double portraitSim) {
        this.portraitSim = portraitSim;
    }

    public Double getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(Double finalScore) {
        this.finalScore = finalScore;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public List<RecommendReasonItem> getReasons() {
        return reasons;
    }

    public void setReasons(List<RecommendReasonItem> reasons) {
        this.reasons = reasons;
    }
}


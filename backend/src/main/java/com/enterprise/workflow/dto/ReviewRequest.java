package com.enterprise.workflow.dto;

public class ReviewRequest {
    private String comment;
    private String action; // APPROVED, REJECTED, CHANGES_REQUESTED

    public ReviewRequest() {}

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}

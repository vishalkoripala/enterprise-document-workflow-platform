package com.enterprise.workflow.model;

public enum DocumentStatus {
    UPLOADED,
    CLASSIFIED,
    TEXT_EXTRACTED,
    METADATA_EXTRACTED,
    SUMMARY_GENERATED,
    REVIEWER_ASSIGNED,
    REVIEW_STARTED,
    APPROVED,
    REJECTED,
    CHANGES_REQUESTED
}

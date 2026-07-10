package com.enterprise.workflow.dto;

import java.time.LocalDateTime;

public class CommentDTO {
    @com.fasterxml.jackson.annotation.JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING)
    private Long id;
    private String username;
    private String comment;
    private String statusAtComment;
    private LocalDateTime createdAt;

    public CommentDTO() {}

    public CommentDTO(Long id, String username, String comment, String statusAtComment, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.comment = comment;
        this.statusAtComment = statusAtComment;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getStatusAtComment() {
        return statusAtComment;
    }

    public void setStatusAtComment(String statusAtComment) {
        this.statusAtComment = statusAtComment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

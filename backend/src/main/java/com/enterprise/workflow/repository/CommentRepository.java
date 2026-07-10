package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Comment;
import com.enterprise.workflow.model.Document;
import java.util.List;

public interface CommentRepository {
    List<Comment> findByDocumentOrderByCreatedAtAsc(Document document);
    Comment save(Comment comment);
}

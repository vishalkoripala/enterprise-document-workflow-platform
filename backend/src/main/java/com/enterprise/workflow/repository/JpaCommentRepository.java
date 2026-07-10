package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Comment;
import com.enterprise.workflow.model.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaCommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByDocumentOrderByCreatedAtAsc(Document document);
}

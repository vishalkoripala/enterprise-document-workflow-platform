package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Comment;
import com.enterprise.workflow.model.Document;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@Profile({"local", "default"})
public class LocalCommentRepositoryImpl implements CommentRepository {

    private final JpaCommentRepository jpaCommentRepository;

    public LocalCommentRepositoryImpl(JpaCommentRepository jpaCommentRepository) {
        this.jpaCommentRepository = jpaCommentRepository;
    }

    @Override
    public List<Comment> findByDocumentOrderByCreatedAtAsc(Document document) {
        return jpaCommentRepository.findByDocumentOrderByCreatedAtAsc(document);
    }

    @Override
    public Comment save(Comment comment) {
        return jpaCommentRepository.save(comment);
    }
}

package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.Comment;
import com.enterprise.workflow.model.Document;
import com.enterprise.workflow.model.DocumentStatus;
import com.enterprise.workflow.model.dynamo.CommentDynamo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Repository
@Profile("aws")
public class AwsCommentRepositoryImpl implements CommentRepository {

    private final DynamoDbTable<CommentDynamo> table;
    private final UserRepository userRepository;

    public AwsCommentRepositoryImpl(DynamoDbEnhancedClient enhancedClient, UserRepository userRepository) {
        this.table = enhancedClient.table("Comments", TableSchema.fromBean(CommentDynamo.class));
        this.userRepository = userRepository;
    }

    private Comment mapToComment(CommentDynamo dynamo) {
        if (dynamo == null) return null;
        Comment c = new Comment();
        c.setId(dynamo.getId());
        c.setComment(dynamo.getComment());
        if (dynamo.getStatusAtComment() != null) {
            c.setStatusAtComment(DocumentStatus.valueOf(dynamo.getStatusAtComment()));
        }
        if (dynamo.getCreatedAt() != null) {
            c.setCreatedAt(LocalDateTime.parse(dynamo.getCreatedAt()));
        }
        if (dynamo.getDocumentId() != null) {
            Document doc = new Document();
            doc.setId(dynamo.getDocumentId());
            c.setDocument(doc);
        }
        if (dynamo.getEmail() != null) {
            userRepository.findByEmail(dynamo.getEmail()).ifPresent(c::setUser);
        }
        return c;
    }

    private CommentDynamo mapToDynamo(Comment c) {
        if (c == null) return null;
        CommentDynamo dynamo = new CommentDynamo();
        dynamo.setId(c.getId());
        dynamo.setComment(c.getComment());
        if (c.getStatusAtComment() != null) {
            dynamo.setStatusAtComment(c.getStatusAtComment().name());
        }
        if (c.getCreatedAt() != null) {
            dynamo.setCreatedAt(c.getCreatedAt().toString());
        }
        if (c.getDocument() != null) {
            dynamo.setDocumentId(c.getDocument().getId());
        }
        if (c.getUser() != null) {
            dynamo.setEmail(c.getUser().getEmail());
        }
        return dynamo;
    }

    @Override
    public List<Comment> findByDocumentOrderByCreatedAtAsc(Document document) {
        List<Comment> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> {
                if (document.getId().equals(item.getDocumentId())) {
                    Comment c = mapToComment(item);
                    c.setDocument(document); // set back full document
                    list.add(c);
                }
            });
            list.sort((c1, c2) -> c1.getCreatedAt().compareTo(c2.getCreatedAt()));
        } catch (Exception e) {
            System.err.println("Error listing comments by document from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public Comment save(Comment comment) {
        if (comment.getId() == null) {
            comment.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
            comment.setCreatedAt(LocalDateTime.now());
        }
        CommentDynamo dynamo = mapToDynamo(comment);
        try {
            table.putItem(dynamo);
        } catch (Exception e) {
            System.err.println("Error saving comment to DynamoDB: " + e.getMessage());
        }
        return comment;
    }
}

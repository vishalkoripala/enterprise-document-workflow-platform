package com.enterprise.workflow.service;

import com.enterprise.workflow.model.Notification;
import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.dynamo.NotificationDynamo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Profile("aws")
public class AwsNotificationService implements NotificationService {

    private final DynamoDbTable<NotificationDynamo> table;
    private final SnsClient snsClient;

    @Value("${aws.sns.topic-arn}")
    private String topicArn;

    public AwsNotificationService(DynamoDbEnhancedClient enhancedClient, SnsClient snsClient) {
        this.table = enhancedClient.table("Notifications", TableSchema.fromBean(NotificationDynamo.class));
        this.snsClient = snsClient;
        try {
            this.table.createTable();
        } catch (Exception e) {}
    }

    private Notification mapToNotification(NotificationDynamo d) {
        if (d == null) return null;
        Notification n = new Notification();
        n.setId(d.getId());
        n.setTitle(d.getTitle());
        n.setMessage(d.getMessage());
        n.setRead(d.isRead());
        n.setCreatedAt(LocalDateTime.parse(d.getCreatedAt()));
        
        User user = new User();
        user.setEmail(d.getUserId());
        n.setUser(user);
        
        return n;
    }

    @Override
    public void sendNotification(User user, String title, String message) {
        long timestamp = System.currentTimeMillis();
        long numericId = ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
        
        NotificationDynamo d = new NotificationDynamo();
        d.setUserId(user.getEmail());
        d.setNotificationId("NOTIF#" + timestamp + "#" + UUID.randomUUID().toString().substring(0, 8));
        d.setId(numericId);
        d.setTitle(title);
        d.setMessage(message);
        d.setRead(false);
        d.setCreatedAt(LocalDateTime.now().toString());

        try {
            table.putItem(d);
        } catch (Exception e) {
            System.err.println("Error saving notification to DynamoDB: " + e.getMessage());
        }

        if (topicArn != null && !topicArn.isEmpty() && !"arn:aws:sns:us-east-1:123456789012:enterprise-workflow-notifications".equals(topicArn)) {
            try {
                String fullSnsMessage = String.format(
                        "Alert for User: %s\nSubject: %s\nDetails: %s\n\nGenerated automatically by Workflow AI.",
                        user.getEmail(), title, message
                );
                PublishRequest publishRequest = PublishRequest.builder()
                        .topicArn(topicArn)
                        .subject("Workflow AI: " + title)
                        .message(fullSnsMessage)
                        .build();
                snsClient.publish(publishRequest);
            } catch (Exception e) {
                System.err.println("Error publishing notification to SNS: " + e.getMessage());
                // Silently swallow the exception so the app doesn't crash on 500 error
            }
        }
    }

    @Override
    public List<Notification> getNotificationsForUser(User user) {
        List<Notification> list = new ArrayList<>();
        try {
            table.query(QueryConditional.keyEqualTo(Key.builder().partitionValue(user.getEmail()).build()))
                    .stream()
                    .flatMap(page -> page.items().stream())
                    .forEach(d -> list.add(mapToNotification(d)));
            
            list.sort((n1, n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()));
        } catch (Exception e) {
            System.err.println("Error querying notifications from DynamoDB: " + e.getMessage());
        }
        return list;
    }

    @Override
    public long countUnreadNotifications(User user) {
        return getNotificationsForUser(user).stream()
                .filter(n -> !n.isRead())
                .count();
    }

    @Override
    public void markAsRead(Long notificationId, User user) {
        try {
            for (NotificationDynamo item : table.query(QueryConditional.keyEqualTo(Key.builder().partitionValue(user.getEmail()).build())).items()) {
                if (notificationId.equals(item.getId())) {
                    item.setRead(true);
                    table.putItem(item);
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Error marking notification as read in DynamoDB: " + e.getMessage());
        }
    }

    @Override
    public void markAllAsRead(User user) {
        try {
            for (NotificationDynamo item : table.query(QueryConditional.keyEqualTo(Key.builder().partitionValue(user.getEmail()).build())).items()) {
                if (!item.isRead()) {
                    item.setRead(true);
                    table.putItem(item);
                }
            }
        } catch (Exception e) {
            System.err.println("Error marking all notifications as read in DynamoDB: " + e.getMessage());
        }
    }
}

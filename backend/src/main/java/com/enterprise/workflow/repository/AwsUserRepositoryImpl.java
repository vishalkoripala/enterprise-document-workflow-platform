package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.Role;
import com.enterprise.workflow.model.dynamo.UserDynamo;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.enhanced.dynamodb.*;
import software.amazon.awssdk.enhanced.dynamodb.model.QueryConditional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

@Repository
@Profile("aws")
public class AwsUserRepositoryImpl implements UserRepository {

    private final DynamoDbTable<UserDynamo> table;

    public AwsUserRepositoryImpl(DynamoDbEnhancedClient enhancedClient) {
        this.table = enhancedClient.table("Users", TableSchema.fromBean(UserDynamo.class));
        try {
            this.table.createTable();
        } catch (Exception e) {}
    }

    private User mapToUser(UserDynamo dynamo) {
        if (dynamo == null) return null;
        User u = new User();
        u.setId(dynamo.getId());
        u.setFullName(dynamo.getFullName());
        u.setPassword(dynamo.getPassword());
        u.setEmail(dynamo.getEmail());
        u.setRole(Role.valueOf(dynamo.getRole()));
        u.setActive(dynamo.isActive());
        return u;
    }

    private UserDynamo mapToDynamo(User u) {
        if (u == null) return null;
        UserDynamo d = new UserDynamo();
        d.setFullName(u.getFullName());
        d.setId(u.getId());
        d.setPassword(u.getPassword());
        d.setEmail(u.getEmail());
        d.setRole(u.getRole().name());
        d.setActive(u.isActive());
        return d;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        try {
            UserDynamo d = table.getItem(Key.builder().partitionValue(email).build());
            return Optional.ofNullable(mapToUser(d));
        } catch (Exception e) {
            System.err.println("Error reading user from DynamoDB: " + e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public List<User> findByRole(Role role) {
        List<User> list = new ArrayList<>();
        try {
            DynamoDbIndex<UserDynamo> index = table.index("Role-index");
            index.query(QueryConditional.keyEqualTo(Key.builder().partitionValue(role.name()).build()))
                    .forEach(page -> page.items().forEach(item -> list.add(mapToUser(item))));
        } catch (Exception e) {
            try {
                table.scan().items().forEach(item -> {
                    if (role.name().equals(item.getRole())) {
                        list.add(mapToUser(item));
                    }
                });
            } catch (Exception ex) {
                System.err.println("Error scanning users from DynamoDB: " + ex.getMessage());
            }
        }
        return list;
    }

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            user.setId(ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE));
        }
        UserDynamo d = mapToDynamo(user);
        table.putItem(d);
        return user;
    }

    @Override
    public Optional<User> findById(Long id) {
        try {
            for (UserDynamo item : table.scan().items()) {
                if (id.equals(item.getId())) {
                    return Optional.ofNullable(mapToUser(item));
                }
            }
        } catch (Exception e) {
            System.err.println("Error scanning users by ID: " + e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        try {
            table.scan().items().forEach(item -> list.add(mapToUser(item)));
        } catch (Exception e) {
            System.err.println("Error scanning users: " + e.getMessage());
        }
        return list;
    }
}

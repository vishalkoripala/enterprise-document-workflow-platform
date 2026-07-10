package com.enterprise.workflow.model.dynamo;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.*;

@DynamoDbBean
public class UserDynamo {
    private String email;
    private Long id;
    private String password;
    private String fullName;
    private String role;
    private boolean active = true;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("Username")
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @DynamoDbAttribute("Id")
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    @DynamoDbAttribute("Password")
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @DynamoDbAttribute("FullName")
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    @DynamoDbSecondaryPartitionKey(indexNames = "Role-index")
    @DynamoDbAttribute("Role")
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    @DynamoDbAttribute("Active")
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

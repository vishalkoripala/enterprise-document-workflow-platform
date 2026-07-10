package com.enterprise.workflow.repository;

import com.enterprise.workflow.model.User;
import com.enterprise.workflow.model.Role;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findByEmail(String email);
    List<User> findByRole(Role role);
    User save(User user);
    Optional<User> findById(Long id);
    List<User> findAll();
}

package com.example.datasource.datasource.service;

import com.example.datasource.datasource.models.User;
import com.example.datasource.datasource.repository.MySQLUserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final MySQLUserRepository mysqlRepository;

    public UserService(MySQLUserRepository mysqlRepository) {
        this.mysqlRepository = mysqlRepository;
    }

    public User createUser(User user, String dataSource) {
        validateUser(user);

        if (existsByEmail(user.getEmail())) {
            throw new RuntimeException("User with email " + user.getEmail() + " already exists");
        }

        return mysqlRepository.save(user);
    }

    private void validateUser(User user) {
        if (user == null) {
            throw new RuntimeException("User cannot be null");
        }
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new RuntimeException("User name is required");
        }
        if (user.getEmail() == null || user.getEmail().trim().isEmpty()) {
            throw new RuntimeException("User email is required");
        }
        if (!isValidEmail(user.getEmail())) {
            throw new RuntimeException("Invalid email format");
        }
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }

    public boolean existsByEmail(String email) {
        return  mysqlRepository.existsByEmail(email);
    }
}

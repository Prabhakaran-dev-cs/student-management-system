package com.college.sms.service;

import com.college.sms.dao.UserDAO;
import com.college.sms.model.User;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UserService {

    private final UserDAO userDAO;

    public UserService(UserDAO userDAO) {
        this.userDAO = Objects.requireNonNull(userDAO);
    }

    public User createUser(User user) {

        validateUser(user);

        String userName = user.getUserName().trim();
        String email = user.getEmail().trim();

        if (userDAO.existsByUserName(userName)) {
            throw new IllegalStateException(
                    "Username already exists"
            );
        }

        if (userDAO.existsByEmail(email)) {
            throw new IllegalStateException(
                    "User email already exists"
            );
        }

        user.updateUsername(userName);
        user.updateEmail(email);

        return userDAO.save(user);
    }

    public Optional<User> getUserById(long userId) {

        validateId(userId);

        return userDAO.findById(userId);
    }

    public Optional<User> getUserByName(String userName) {

        validateRequired(userName, "Username");

        return userDAO.findByName(userName.trim());
    }

    public Optional<User> getUserByEmail(String email) {

        validateRequired(email, "Email");

        return userDAO.findByEmail(email.trim());
    }

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public boolean updateUser(User user) {

        validateUser(user);

        if (user.getUserId() == null || user.getUserId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid user ID is required"
            );
        }

        User existing = userDAO.findById(user.getUserId())
                .orElseThrow(() -> new IllegalStateException(
                        "User does not exist"
                ));

        String userName = user.getUserName().trim();
        String email = user.getEmail().trim();

        Optional<User> sameName = userDAO.findByName(userName);

        if (sameName.isPresent() &&
                !sameName.get().getUserId().equals(user.getUserId())) {
            throw new IllegalStateException(
                    "Username already belongs to another user"
            );
        }

        if (!existing.getEmail().equalsIgnoreCase(email) &&
                userDAO.existsByEmail(email)) {
            throw new IllegalStateException(
                    "Email already belongs to another user"
            );
        }

        user.updateUsername(userName);
        user.updateEmail(email);

        return userDAO.update(user);
    }

    public boolean updateLastLogin(long userId) {

        validateId(userId);

        userDAO.findById(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "User does not exist"
                ));

        return userDAO.updateLastLogin(userId);
    }

    private void validateUser(User user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "User cannot be null"
            );
        }

        validateRequired(user.getUserName(), "Username");
        validateRequired(user.getPasswordHash(), "Password hash");
        validateRequired(user.getEmail(), "Email");

        if (!user.getEmail().trim().matches(
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Invalid email address"
            );
        }

        if (user.getRole() == null ||
                user.getUserStatus() == null) {
            throw new IllegalArgumentException(
                    "User role and status are required"
            );
        }

        // User model itself validates role/account association.
    }

    private void validateRequired(String value, String field) {

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    field + " cannot be empty"
            );
        }
    }

    private void validateId(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException("Invalid user ID");
        }
    }
}
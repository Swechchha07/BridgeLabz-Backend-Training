package com.greet.service;

import com.greet.model.User;
import com.greet.repository.UserRepository;
import com.greet.util.HashUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Default {@link UserService} implementation.
 *
 * <p>Handles password hashing and uniqueness rules so that servlets only deal
 * with already-validated domain objects.</p>
 */
@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User login(String username, String plainPassword) {
        if (username == null || plainPassword == null) {
            return null;
        }
        User user = userRepository.findByUsername(username.trim());
        if (user == null) {
            return null;
        }
        // Compare the hash of the submitted password with the stored hash.
        String hashed = HashUtil.sha256(plainPassword);
        return hashed.equals(user.getPassword()) ? user : null;
    }

    @Override
    @Transactional
    public boolean register(User user) {
        if (user == null || user.getUsername() == null || user.getUsername().isBlank()) {
            return false;
        }
        String username = user.getUsername().trim();

        if (userRepository.existsByUsername(username)) {
            return false;
        }

        // Default to USER role if none supplied or an invalid value is sent.
        String role = user.getRole();
        if (!"ADMIN".equals(role) && !"USER".equals(role)) {
            role = "USER";
        }

        user.setUsername(username);
        user.setRole(role);
        user.setPassword(HashUtil.sha256(user.getPassword()));

        return userRepository.save(user) == 1;
    }
}

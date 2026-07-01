package com.greet.service;

import com.greet.model.User;

/**
 * Business-logic contract for user authentication and registration.
 */
public interface UserService {

    /**
     * Authenticates a user by username and plain-text password.
     *
     * @param username the submitted username
     * @param plainPassword the submitted plain-text password
     * @return the authenticated {@link User} on success, otherwise {@code null}
     */
    User login(String username, String plainPassword);

    /**
     * Registers a new user. The supplied password is hashed before storage and
     * the username must be unique.
     *
     * @param user the new user (password in plain text)
     * @return {@code true} if registration succeeded, {@code false} if the
     *         username was already taken
     */
    boolean register(User user);
}

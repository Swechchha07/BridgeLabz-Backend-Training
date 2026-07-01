package com.greet.repository;

import com.greet.model.User;

/**
 * Data-access contract for the {@code users} table.
 *
 * <p>Defining an interface keeps the service layer decoupled from the concrete
 * JDBC implementation, which makes the code easier to test and swap out.</p>
 */
public interface UserRepository {

    /**
     * Finds a user by username.
     *
     * @param username the username to look up
     * @return the matching {@link User}, or {@code null} if none exists
     */
    User findByUsername(String username);

    /**
     * Persists a new user.
     *
     * @param user the user to insert (password must already be hashed)
     * @return the number of rows affected (1 on success)
     */
    int save(User user);

    /**
     * Checks whether a username is already taken.
     *
     * @param username the username to check
     * @return {@code true} if a user with that username exists
     */
    boolean existsByUsername(String username);
}

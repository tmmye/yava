package com.ndagani.agrovet.core.repository;

import com.ndagani.agrovet.common.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    /**
     * Finds a user by username.
     *
     * @param username the unique username to look up
     * @return the matching user, or empty if no user exists with that username
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by its database identifier.
     *
     * @param userId the user ID
     * @return the matching user, or empty if not found
     */
    Optional<User> findById(int userId);

    /**
     * Returns all users.
     *
     * @return a list of all user records
     */
    List<User> findAll();
}

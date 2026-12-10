package com.ndagani.agrovet.core.service;

import com.ndagani.agrovet.common.model.User;
import com.ndagani.agrovet.core.repository.UserDao;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserDao userDao;

    public AuthService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Authenticates a user using a BCrypt-hashed password.
     * Passwords are never compared in plain text.
     */
    public Optional<User> login(String username, String plainPassword) {
        if (username == null || username.isBlank() || plainPassword == null || plainPassword.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> userOpt = userDao.findByUsername(username.trim());
        if (userOpt.isEmpty()) {
            return Optional.empty();
        }

        User user = userOpt.get();
        if (!user.isActive()) {
            return Optional.empty();
        }

        String storedHash = user.getPasswordHash();
        if (storedHash == null || storedHash.isBlank()) {
            return Optional.empty();
        }

        boolean matches = BCrypt.checkpw(plainPassword, storedHash);
        return matches ? Optional.of(user) : Optional.empty();
    }

    /**
     * Hashes a password with BCrypt (salted). Only the hash should be stored.
     */
    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }
}

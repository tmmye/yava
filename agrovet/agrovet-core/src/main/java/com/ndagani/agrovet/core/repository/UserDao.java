package com.ndagani.agrovet.core.repository;

import com.ndagani.agrovet.common.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {

    Optional<User> findByUsername(String username);

    Optional<User> findById(int userId);

    List<User> findAll();
}

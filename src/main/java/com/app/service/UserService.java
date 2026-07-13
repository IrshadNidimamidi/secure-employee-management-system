package com.app.service;

import java.util.Optional;

import com.app.entity.User;

public interface UserService {

    User saveUser(User user);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

}
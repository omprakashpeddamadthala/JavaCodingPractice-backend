package com.javacodingpractice.api.service;

import com.javacodingpractice.api.model.User;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserService {

    List<User> findAll();

    Optional<User> findById(@NonNull UUID id);

    User save(@NonNull User user);

    void deleteById(@NonNull UUID id);

    User updateUser(@NonNull UUID id, @NonNull User userDetails);

    org.springframework.data.domain.Page<User> findAll(org.springframework.data.domain.Pageable pageable);

    Optional<User> findByEmail(@NonNull String email);
}

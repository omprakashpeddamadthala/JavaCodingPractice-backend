package com.javacodingpractice.api.service.impl;

import com.javacodingpractice.api.model.User;
import com.javacodingpractice.api.repository.UserRepository;
import com.javacodingpractice.api.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> findById(@NonNull UUID id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional
    public User save(@NonNull User user) {
        return userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteById(@NonNull UUID id) {
        userRepository.deleteById(id);
    }

    @Override
    @Transactional
    public User updateUser(@NonNull UUID id,
            @NonNull User userDetails) {
        return userRepository.findById(id)
                .map(user -> {
                    user.setName(userDetails.getName());
                    user.setEmail(userDetails.getEmail());
                    user.setRole(userDetails.getRole());
                    // Don't update provider info usually for manual updates unless specified
                    return userRepository.save(user);
                })
                .orElseThrow(() -> new RuntimeException("User not found with id " + id));
    }

    @Override
    public org.springframework.data.domain.Page<User> findAll(org.springframework.data.domain.Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    @Override
    public Optional<User> findByEmail(@NonNull String email) {
        return userRepository.findByEmail(email);
    }
}

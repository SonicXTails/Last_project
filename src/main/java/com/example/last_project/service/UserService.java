package com.example.last_project.service;

import com.example.last_project.model.Role;
import com.example.last_project.model.User;
import com.example.last_project.repository.RoleRepository;
import com.example.last_project.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // регистрация обычного читателя
    public User registerReader(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setActive(true);

        Role roleReader = roleRepository.findByName("READER")
                .orElseGet(new java.util.function.Supplier<Role>() {
                    @Override
                    public Role get() {
                        Role r = new Role("READER");
                        return roleRepository.save(r);
                    }
                });

        Set<Role> roles = new HashSet<Role>();
        roles.add(roleReader);
        user.setRoles(roles);

        return userRepository.save(user);
    }

    public List<User> getAll() {
        return userRepository.findAll();
    }

    public Optional<User> getById(Long id) {
        return userRepository.findById(id);
    }

    public void delete(Long id) {
        userRepository.deleteById(id);
    }
}
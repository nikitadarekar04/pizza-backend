package com.pizza.service;

import com.pizza.entity.User;
import com.pizza.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // REGISTER
    public User registerUser(User user) {
        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("CUSTOMER");
        }
        return userRepository.save(user);
    }

    // LOGIN
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    // ADMIN: GET ALL USERS
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ADMIN: UPDATE USER
    public User updateUser(User user) {
        return userRepository.save(user);
    }

    // ADMIN: DELETE USER
    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }
}

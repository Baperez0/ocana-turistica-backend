package com.ocana.turistica.service;

import com.ocana.turistica.dto.UserDTO;
import com.ocana.turistica.dto.request.UpdatePasswordRequest;
import com.ocana.turistica.dto.request.UpdateUserRequest;
import com.ocana.turistica.exception.BadRequestException;
import com.ocana.turistica.model.User;
import com.ocana.turistica.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthService authService;

    @Transactional
    public UserDTO updateUser(String email, UpdateUserRequest request) {
        User user = authService.getUserByEmail(email);

        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }

        User savedUser = userRepository.save(user);
        return authService.convertToDTO(savedUser);
    }

    @Transactional
    public UserDTO updateAvatar(String email, String avatarUrl) {
        User user = authService.getUserByEmail(email);
        user.setAvatarUrl(avatarUrl);
        User savedUser = userRepository.save(user);
        return authService.convertToDTO(savedUser);
    }

    @Transactional
    public Map<String, String> updatePassword(String email, UpdatePasswordRequest request) {
        User user = authService.getUserByEmail(email);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Password updated successfully");
        return response;
    }

    @Transactional
    public Map<String, String> deleteAccount(String email, String currentPassword) {
        User user = authService.getUserByEmail(email);

        if (currentPassword == null || !passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadRequestException("Contraseña actual incorrecta");
        }

        user.setIsActive(false);
        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Account deleted successfully");
        return response;
    }
}

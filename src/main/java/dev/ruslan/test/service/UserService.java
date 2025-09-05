package dev.ruslan.test.service;

import dev.ruslan.test.dto.CreateUserRequest;
import dev.ruslan.test.dto.RoleResponse;
import dev.ruslan.test.dto.UpdateUserRequest;
import dev.ruslan.test.dto.UserResponse;
import dev.ruslan.test.entity.Role;
import dev.ruslan.test.entity.User;
import dev.ruslan.test.exception.DuplicateResourceException;
import dev.ruslan.test.exception.ResourceNotFoundException;
import dev.ruslan.test.repository.RoleRepository;
import dev.ruslan.test.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    @Autowired
    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException("User with phone number " + request.getPhoneNumber() + " already exists");
        }

        Role role = roleRepository.findByRoleName(request.getRoleName())
                .orElseGet(() -> {
                    Role newRole = new Role(request.getRoleName());
                    return roleRepository.save(newRole);
                });

        User user = new User(request.getFio(), request.getPhoneNumber(), request.getAvatar(), role);
        user = userRepository.save(user);

        return mapToUserResponse(user);
    }

    @Cacheable(value = "users", key = "#userId")
    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID userId) {
        User user = userRepository.findByIdWithRole(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        return mapToUserResponse(user);
    }

    @CacheEvict(value = "users", key = "#userId")
    @Transactional
    public UserResponse updateUser(UUID userId, UpdateUserRequest request) {
        if (!request.hasUpdates()) {
            throw new IllegalArgumentException("No fields to update provided");
        }

        User existingUser = userRepository.findByIdWithRole(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (request.getPhoneNumber() != null &&
                !request.getPhoneNumber().equals(existingUser.getPhoneNumber()) &&
                userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            throw new DuplicateResourceException("User with phone number " + request.getPhoneNumber() + " already exists");
        }

        if (request.getFio() != null) {
            existingUser.setFio(request.getFio());
        }
        if (request.getPhoneNumber() != null) {
            existingUser.setPhoneNumber(request.getPhoneNumber());
        }
        if (request.getAvatar() != null) {
            existingUser.setAvatar(request.getAvatar());
        }
        if (request.getRoleName() != null) {
            Role role = roleRepository.findByRoleName(request.getRoleName())
                    .orElseGet(() -> {
                        Role newRole = new Role(request.getRoleName());
                        return roleRepository.save(newRole);
                    });
            existingUser.setRole(role);
        }

        User updatedUser = userRepository.save(existingUser);
        return mapToUserResponse(updatedUser);
    }

    @CacheEvict(value = "users", key = "#userId")
    @Transactional
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        userRepository.delete(user);

        Role role = user.getRole();
        if (role != null && userRepository.findAllWithRole().stream().noneMatch(u -> u.getRole().getId().equals(role.getId()))) {
            roleRepository.delete(role);
        }
    }

    private UserResponse mapToUserResponse(User user) {
        RoleResponse roleResponse = new RoleResponse(user.getRole().getId(), user.getRole().getRoleName());
        return new UserResponse(user.getId(), user.getFio(), user.getPhoneNumber(), user.getAvatar(), roleResponse);
    }
}
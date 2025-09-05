package dev.ruslan.test.controller;

import dev.ruslan.test.dto.CreateUserRequest;
import dev.ruslan.test.dto.UpdateUserRequest;
import dev.ruslan.test.dto.UserResponse;
import dev.ruslan.test.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class UserController {

    private final UserService userService;

    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/createNewUser")
    public ResponseEntity<UserResponse> createNewUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse userResponse = userService.createUser(request);
        return new ResponseEntity<>(userResponse, HttpStatus.CREATED);
    }

    @GetMapping("/users")
    public ResponseEntity<UserResponse> getUser(@RequestParam("userID") UUID userID) {
        UserResponse userResponse = userService.getUserById(userID);
        return ResponseEntity.ok(userResponse);
    }

    @PutMapping("/userDetailsUpdate")
    public ResponseEntity<UserResponse> updateUserDetails(
            @RequestParam("userID") UUID userID,
            @RequestBody(required = false) UpdateUserRequest requestBody,
            @RequestParam(required = false) String fio,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String avatar,
            @RequestParam(required = false) String roleName) {

        UpdateUserRequest request;

        if (requestBody != null) {
            request = requestBody;
        } else {
            request = new UpdateUserRequest(fio, phoneNumber, avatar, roleName);
        }

        UserResponse userResponse = userService.updateUser(userID, request);
        return ResponseEntity.ok(userResponse);
    }

    @DeleteMapping("/users")
    public ResponseEntity<Void> deleteUser(@RequestParam("userID") UUID userID) {
        userService.deleteUser(userID);
        return ResponseEntity.noContent().build();
    }
}
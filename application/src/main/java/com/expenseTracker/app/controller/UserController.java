package com.expenseTracker.app.controller;

import com.expenseTracker.domain.model.User;
import com.expenseTracker.domain.model.UserRequest;
import com.expenseTracker.domain.port.in.GetUserService;
import com.expenseTracker.domain.port.in.SaveUserService;
import com.expenseTracker.domain.port.in.SaveUserService.SaveUserCommand;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final SaveUserService saveUserService;
    private final GetUserService getUserService;

    public UserController(SaveUserService saveUserService, GetUserService getUserService) {
        this.saveUserService = saveUserService;
        this.getUserService = getUserService;
    }

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody UserRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(saveUserService.createUser(toCommand(request)));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<User> getUser(@PathVariable String userId) {
        return ResponseEntity.ok(getUserService.getById(userId));
    }

    /** Look up a user by email, e.g. so the UI can find an existing user's id. */
    @GetMapping
    public ResponseEntity<User> findUserByEmail(@RequestParam String email) {
        return ResponseEntity.ok(getUserService.getByEmail(email));
    }

    /** Replaces the user's details; omitted optional fields (phone, currency) are reset to their defaults. */
    @PutMapping("/{userId}")
    public ResponseEntity<User> updateUser(@PathVariable String userId, @RequestBody UserRequest request) {
        return ResponseEntity.ok(saveUserService.updateUser(userId, toCommand(request)));
    }

    private static SaveUserCommand toCommand(UserRequest request) {
        return new SaveUserCommand(request.name(), request.email(), request.phone(), request.currency());
    }
}

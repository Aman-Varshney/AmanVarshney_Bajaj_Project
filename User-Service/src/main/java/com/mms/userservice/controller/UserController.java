package com.mms.userservice.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mms.userservice.dto.LoginRequest;
import com.mms.userservice.dto.LoginResponse;
import com.mms.userservice.dto.RegisterRequest;
import com.mms.userservice.dto.UpdateProfileRequest;
import com.mms.userservice.dto.UserResponse;
import com.mms.userservice.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody RegisterRequest request) {

        UserResponse response = userService.registerUser(request);

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> loginUser(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = userService.loginUser(request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/me")
    public ResponseEntity<Map<String, Object>> getCurrentUser(
            Authentication authentication) {

        Map<String, Object> userDetails = new HashMap<>();

        
        userDetails.put("email", authentication.getName());
        userDetails.put("authorities", authentication.getAuthorities());

        return ResponseEntity.ok(userDetails);
    }
    

    @GetMapping("/profile")
    public ResponseEntity<UserResponse> getUserProfile(
    		Authentication authentication) {

    	UserResponse response =
    			userService.getUserProfile(authentication.getName());

    	return ResponseEntity.ok(response);
    }

    @PutMapping("/profile")
    public ResponseEntity<UserResponse> updateUserProfile(
    		Authentication authentication,
    		@Valid @RequestBody UpdateProfileRequest request) {

    	UserResponse response = userService.updateUserProfile(
    			authentication.getName(), request
    			);

    	return ResponseEntity.ok(response);
    }

}

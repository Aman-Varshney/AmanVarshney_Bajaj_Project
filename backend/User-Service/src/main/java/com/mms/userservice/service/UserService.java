package com.mms.userservice.service;

import java.util.Locale;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.mms.userservice.dto.LoginRequest;
import com.mms.userservice.dto.LoginResponse;
import com.mms.userservice.dto.RegisterRequest;
import com.mms.userservice.dto.UpdateProfileRequest;
import com.mms.userservice.dto.UserResponse;
import com.mms.userservice.entity.User;
import com.mms.userservice.enums.UserRole;
import com.mms.userservice.exception.DuplicateEmailException;
import com.mms.userservice.exception.UserNotFoundException;
import com.mms.userservice.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final long jwtExpirationMs;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,JwtService jwtService,
                       @Value("${app.jwt.expiration-ms}") long jwtExpirationMs) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtExpirationMs = jwtExpirationMs;
    }

    public UserResponse registerUser(RegisterRequest request) {

        String email = request.getEmail()
                              .trim()
                              .toLowerCase(Locale.ROOT);

        // 1. Check whether email already exists
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(
                "User already registered with this email"
            );
        }

        // 2. Create User entity
        User user = new User();

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);

        // 3. Encode password
        user.setPassword(
            passwordEncoder.encode(request.getPassword())
        );

        // 4. Assign default role
        user.setRole(UserRole.EMPLOYEE);

        // 5. Save user in database
        User savedUser = userRepository.save(user);

        // 6. Return response without password
        return new UserResponse(
            savedUser.getId(),
            savedUser.getFirstName(),
            savedUser.getLastName(),
            savedUser.getEmail(),
            savedUser.getRole(),
            savedUser.getCreatedAt()
        );
    }
    

    public LoginResponse loginUser(LoginRequest request) {

    	String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

    	User user = userRepository.findByEmail(email)
    			.orElseThrow(() -> new BadCredentialsException(
    					"Invalid email or password"
    					));
    	
    	if (!user.isActive()) {
    	    throw new DisabledException("Your account has been deactivated");
    	}

    	if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
    		throw new BadCredentialsException(
    				"Invalid email or password"
    				);
    	}

    	String token = jwtService.generateToken(
    			user.getEmail(),
    			user.getRole().name()
    			);

    	UserResponse userResponse = new UserResponse(
    			user.getId(),
    			user.getFirstName(),
    			user.getLastName(),
    			user.getEmail(),
    			user.getRole(),
    			user.getCreatedAt()
    			);

    	return new LoginResponse(
    			token,
    			"Bearer",
    			jwtExpirationMs,
    			userResponse
    			);
    }
    
    public Page<UserResponse> getAllUsers(
            Pageable pageable, String keyword) {

        Page<User> users;

        if (keyword == null || keyword.isBlank()) {
            users = userRepository.findAll(pageable);
        } else {
            users = userRepository.searchUsers(
                    keyword.trim(), pageable);
        }

        return users.map(user -> new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt()
        ));
    }
    

    public UserResponse getUserProfile(String email) {

    	User user = userRepository.findByEmail(email)
    			.orElseThrow(() -> new UserNotFoundException(
    					"User profile not found"
    					));

    	return new UserResponse(
    			user.getId(),
    			user.getFirstName(),
    			user.getLastName(),
    			user.getEmail(),
    			user.getRole(),
    			user.getCreatedAt()
    			);
    }

    public UserResponse updateUserProfile(
    		String email, UpdateProfileRequest request) {

    	User user = userRepository.findByEmail(email)
    			.orElseThrow(() -> new UserNotFoundException(
    					"User profile not found"
    					));

    	user.setFirstName(request.getFirstName().trim());
    	user.setLastName(request.getLastName().trim());

    	User updatedUser = userRepository.save(user);

    	return new UserResponse(
    			updatedUser.getId(),
    			updatedUser.getFirstName(),
    			updatedUser.getLastName(),
    			updatedUser.getEmail(),
    			updatedUser.getRole(),
    			updatedUser.getCreatedAt()
    			);
    }
    
    public String updateAccountStatus(Long userId, boolean active) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(
                        "User not found with ID: " + userId
                ));

        user.setActive(active);
        userRepository.save(user);

        return active
                ? "User account activated successfully"
                : "User account deactivated successfully";
    }

}


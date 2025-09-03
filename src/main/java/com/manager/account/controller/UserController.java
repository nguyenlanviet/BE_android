package com.manager.account.controller;

import com.manager.account.data.request.LoginRequest;
import com.manager.account.data.request.UserRequest;
import com.manager.account.data.request.UserUpdateRequest;
import com.manager.account.data.response.UserResponse;
import com.manager.account.model.User;
import com.manager.account.repository.UserRepository;
import com.manager.account.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserRequest request) {
        if (userRepository.existsByEmployeeIdAndServer(request.getEmployeeId(), request.getServer())) {
            Map<String, Object> response = new HashMap<>();
            response.put("code", 1);
            response.put("message", "Employee ID already exists. Server " + request.getServer());
            return ResponseEntity.badRequest().body(response);
        }

        String encodedPassword = passwordEncoder.encode(request.getPassword());

        User user = new User(
                request.getEmployeeId(),
                request.getDisplayName(),
                request.getRole(),
                LocalDateTime.now(),
                request.getCreatedBy(),
                encodedPassword,
                request.getServer()
        );
        userRepository.save(user);
        String token = jwtUtil.generateToken(user);
        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("message", "User registered successfully");
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest request) {
        Optional<User> userOpt = userRepository.findByEmployeeIdAndServer(request.getEmployeeId(), request.getServer());
        Map<String, Object> response = new HashMap<>();
        if (userOpt.isEmpty()) {
            response.put("code", 1);
            response.put("message", "Employee ID does not exist. Server " + request.getServer());
            return ResponseEntity.status(401).body(response);
        }
        User user = userOpt.get();
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            response.put("code", 1);
            response.put("message", "Incorrect password. Server " + request.getServer());
            return ResponseEntity.status(401).body(response);
        }
        String token = jwtUtil.generateToken(user);

        response.put("code", 0);
        response.put("message", "User logged in successfully");
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/getInfo")
    public ResponseEntity<?> getUserInfo(HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();
        Claims claims = (Claims) request.getAttribute("claims");
        if (claims == null) {
            response.put("code", 1);
            response.put("message", "Token invalid or missing");
            return ResponseEntity.status(401).body(response);
        }

        String employeeId = claims.getSubject();
        String server = claims.get("server", String.class);

        Optional<User> userOpt = userRepository.findByEmployeeIdAndServer(employeeId, server);
        if (userOpt.isEmpty()) {
            response.put("code", 1);
            response.put("message", "User not found");
            return ResponseEntity.status(404).body(response);
        }

        User user = userOpt.get();

        response.put("employeeId", user.getEmployeeId());
        response.put("displayName", user.getDisplayName());
        response.put("role", user.getRole());
        response.put("createdAt", user.getCreatedAt());
        response.put("createdBy", user.getCreatedBy());

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<?> getUsersByServer(@RequestParam String server) {
        List<User> users = userRepository.findByServer(server);

        List<UserResponse> userResponses = users.stream()
                .map(user -> new UserResponse(
                        user.getEmployeeId(),
                        user.getDisplayName(),
                        user.getRole(),
                        user.getCreatedAt(),
                        user.getCreatedBy()
                ))
                .collect(Collectors.toList());

        Map<String, Object> response = new HashMap<>();
        response.put("code", 0);
        response.put("message", "List user of server " + server);
        response.put("data", userResponses);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{server}/{employeeId}")
    public ResponseEntity<?> updateUser(
            @PathVariable String server,
            @PathVariable String employeeId,
            @RequestBody UserUpdateRequest request
    ) {
        Map<String, Object> response = new HashMap<>();
        Optional<User> userOpt = userRepository.findByEmployeeIdAndServer(employeeId, server);

        if (userOpt.isEmpty()) {
            response.put("code", 1);
            response.put("message", "User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        User user = userOpt.get();

        if (request.getDisplayName() != null) {
            user.setDisplayName(request.getDisplayName());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            user.setPassword(encodedPassword);
        }

        if (request.getRole() != null) {
            user.setRole(request.getRole());
        }

        userRepository.save(user);

        response.put("code", 0);
        response.put("message", "User updated successfully");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{server}/{employeeId}")
    public ResponseEntity<?> deleteUser(
            @PathVariable String server,
            @PathVariable String employeeId
    ) {
        Map<String, Object> response = new HashMap<>();
        Optional<User> userOpt = userRepository.findByEmployeeIdAndServer(employeeId, server);

        if (userOpt.isEmpty()) {
            response.put("code", 1);
            response.put("message", "User not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        User user = userOpt.get();

        userRepository.delete(user);

        response.put("code", 0);
        response.put("message", "Delete user successfully");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/count-by-server")
    public ResponseEntity<?> countUsersByServer(@RequestParam String server) {
        long totalUsers = userRepository.countByServer(server);
        return ResponseEntity.ok(Map.of(
                "code", 0,
                "message", "Success",
                "data", totalUsers
        ));
    }
}

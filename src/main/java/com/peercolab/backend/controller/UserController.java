package com.peercolab.backend.controller;

import com.peercolab.backend.dto.AssignTeacherRequest;
import com.peercolab.backend.entity.User;
import com.peercolab.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = {
        "http://localhost:5173",
        "https://peer-colab-frontend.vercel.app",
        "https://peer-colab-frontend-git-main-harsha2257s-projects.vercel.app"
})
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @RequestMapping(value = "/**", method = RequestMethod.OPTIONS)
    public ResponseEntity<?> handleOptions() {
        return ResponseEntity.ok().build();
    }

    @GetMapping("/users")
    public List<User> getUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User request) {
        String inputId = request.getId() != null ? request.getId().trim() : "";
        String inputEmail = request.getEmail() != null ? request.getEmail().trim() : "";
        String inputPassword = request.getPassword() != null ? request.getPassword().trim() : "";

        User user = null;

        if (!inputId.isEmpty()) {
            user = userRepository.findById(inputId).orElse(null);
        }

        if (user == null && !inputEmail.isEmpty()) {
            user = userRepository.findByEmailIgnoreCase(inputEmail);
        }

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        String savedPassword = user.getPassword() != null ? user.getPassword().trim() : "";

        if (!savedPassword.equals(inputPassword)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        return ResponseEntity.ok(user);
    }

    @PostMapping("/signup")
    public Map<String, Object> signup(@RequestBody SignupRequest request) {
        Map<String, Object> response = new HashMap<>();

        String id = request.getId() != null ? request.getId().trim() : "";
        String fullName = request.getFull_name() != null ? request.getFull_name().trim() : "";
        String email = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";
        String password = request.getPassword() != null ? request.getPassword().trim() : "";
        String role = request.getRole() != null && !request.getRole().trim().isEmpty()
                ? request.getRole().trim().toLowerCase()
                : "student";

        if (id.isEmpty() || fullName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            response.put("success", false);
            response.put("message", "All fields are required");
            return response;
        }

        if (userRepository.existsById(id)) {
            response.put("success", false);
            response.put("message", "User ID already exists");
            return response;
        }

        User existingEmailUser = userRepository.findByEmailIgnoreCase(email);
        if (existingEmailUser != null) {
            response.put("success", false);
            response.put("message", "Email already exists");
            return response;
        }

        User user = new User();
        user.setId(id);
        user.setFull_name(fullName);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole(role);
        user.setTeacher_id(null);

        userRepository.save(user);

        response.put("success", true);
        response.put("message", "Signup successful");
        return response;
    }

    @PostMapping("/users")
    public User addUser(@RequestBody User user) {
        if (user.getEmail() != null) {
            user.setEmail(user.getEmail().trim().toLowerCase());
        }
        if (user.getPassword() != null) {
            user.setPassword(user.getPassword().trim());
        }
        if (user.getId() != null) {
            user.setId(user.getId().trim());
        }
        if (user.getFull_name() != null) {
            user.setFull_name(user.getFull_name().trim());
        }
        if (user.getRole() != null) {
            user.setRole(user.getRole().trim().toLowerCase());
        }

        return userRepository.save(user);
    }

    @DeleteMapping("/users/{id}")
    public Map<String, Object> deleteUser(@PathVariable String id) {
        Map<String, Object> response = new HashMap<>();

        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "User deleted");
        } else {
            response.put("success", false);
            response.put("message", "User not found");
        }

        return response;
    }

    @PostMapping("/assign-teacher")
    public Map<String, Object> assignTeacher(@RequestBody AssignTeacherRequest request) {
        Map<String, Object> response = new HashMap<>();

        if (request.getStudentId() == null || request.getStudentId().trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Student ID is required");
            return response;
        }

        User user = userRepository.findById(request.getStudentId().trim()).orElse(null);

        if (user == null) {
            response.put("success", false);
            response.put("message", "Student not found");
            return response;
        }

        user.setTeacher_id(request.getTeacherId() != null ? request.getTeacherId().trim() : null);
        userRepository.save(user);

        response.put("success", true);
        response.put("message", "Teacher assigned successfully");
        response.put("studentId", request.getStudentId());
        response.put("teacherId", request.getTeacherId());

        return response;
    }
}
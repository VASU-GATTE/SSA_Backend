package com.studyassistant.controller;

import com.studyassistant.entity.LoginResponse;
import com.studyassistant.entity.User;
import com.studyassistant.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "https://ssa-frontend-rho.vercel.app/") // Change when deployed
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // ===========================
    // Register
    // ===========================

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody User user) {

        try {

            userService.save(user);

            return ResponseEntity.ok("User Registered Successfully");

        } catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());

        } catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Something went wrong.");

        }

    }

    // ===========================
    // Login
    // ===========================

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        try {

            User loggedUser =
                    userService.login(user.getEmail(), user.getPassword());

            // Temporary token (replace with JWT later)
            String token = UUID.randomUUID().toString();

            LoginResponse response =
                    new LoginResponse(
                            token,
                            loggedUser.getName(),
                            loggedUser.getEmail()
                    );

            return ResponseEntity.ok(response);

        }

        catch (RuntimeException e) {

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(e.getMessage());

        }

        catch (Exception e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Login Failed.");

        }

    }

}
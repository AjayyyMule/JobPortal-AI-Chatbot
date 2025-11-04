

package com.jobportal.controller;

import com.jobportal.model.User;
import com.jobportal.model.UserPreferences;
import com.jobportal.repository.UserPreferencesRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/preferences")
public class UserPreferencesController {
	@Autowired
    private UserPreferencesRepository preferencesRepository;
	@Autowired
    private UserRepository userRepository;
	@Autowired
	private JwtUtil jwtUtil;
    
    

   

	private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

    // =========================================================
    //  POST /api/preferences  → Create or Update user preferences
    // =========================================================
    @PostMapping
    public ResponseEntity<?> savePreferences(@RequestBody Map<String, Object> data,
                                             HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null || !jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing token");
        }

        String email = jwtUtil.extractEmail(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserPreferences preferences = preferencesRepository.findByUser(user)
                .orElse(new UserPreferences());

        preferences.setUser(user);
        preferences.setRoleTitle((String) data.get("roleTitle"));
        preferences.setSkills((String) data.get("skills"));
        preferences.setLocation((String) data.get("location"));
        preferences.setRemote((Boolean) data.getOrDefault("remote", false));
        preferences.setExperienceLevel((String) data.get("experienceLevel"));
        preferences.setPreferredSources((String) data.get("preferredSources"));

        preferencesRepository.save(preferences);
        return ResponseEntity.ok("Preferences saved successfully");
    }

    // =========================================================
    //  GET /api/preferences  → Get logged-in user's preferences
    // =========================================================
    @GetMapping
    public ResponseEntity<?> getPreferences(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null || !jwtUtil.validateToken(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing token");
        }

        String email = jwtUtil.extractEmail(token);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserPreferences preferences = preferencesRepository.findByUser(user)
                .orElse(null);

        if (preferences == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No preferences found for user");
        }

        return ResponseEntity.ok(preferences);
    }
}

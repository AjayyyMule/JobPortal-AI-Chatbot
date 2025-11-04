package com.jobportal.controller;

import com.jobportal.model.AppliedJob;
import com.jobportal.model.User;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.AppliedJobService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/applied")
public class AppliedJobController {

    private final AppliedJobService appliedJobService;
    private final UserRepository userRepository;

    public AppliedJobController(AppliedJobService appliedJobService, UserRepository userRepository) {
        this.appliedJobService = appliedJobService;
        this.userRepository = userRepository;
    }

    // Helper: get current user from JWT
    private Optional<User> getCurrentUser(Authentication authentication) {
        String email = authentication.getName();
        return userRepository.findByEmail(email);
    }

    // 1️⃣ POST - Mark job as applied
    @PostMapping
    public ResponseEntity<?> applyJob(@RequestBody AppliedJob job, Authentication authentication) {
        Optional<User> userOpt = getCurrentUser(authentication);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        User user = userOpt.get();
        AppliedJob savedJob = appliedJobService.applyJob(user.getId(), job);

        return ResponseEntity.ok(savedJob);
    }

    // 2️⃣ GET - Get applied jobs of logged-in user
    @GetMapping
    public ResponseEntity<?> getAppliedJobs(Authentication authentication) {
        Optional<User> userOpt = getCurrentUser(authentication);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        User user = userOpt.get();
        List<AppliedJob> jobs = appliedJobService.getUserAppliedJobs(user.getId());
        return ResponseEntity.ok(jobs);
    }

    // 3️⃣ PATCH - Update job status
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body,
            Authentication authentication) {

        String status = body.get("status");
        Optional<User> userOpt = getCurrentUser(authentication);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        User user = userOpt.get();
        Optional<AppliedJob> updated = appliedJobService.updateStatus( id, status);

        return updated
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(Map.of("error", "Job not found")));
    }
}

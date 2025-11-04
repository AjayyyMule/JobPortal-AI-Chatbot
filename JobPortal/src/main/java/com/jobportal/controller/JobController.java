package com.jobportal.controller;

import com.jobportal.model.Job;
import com.jobportal.model.User;
import com.jobportal.repository.JobRepository;
import com.jobportal.repository.UserRepository;
import com.jobportal.security.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

	@Autowired
    private JobRepository jobRepository;
	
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

    private Optional<User> getAuthenticatedUser(HttpServletRequest request) {
        String token = extractToken(request);
        if (token == null || !jwtUtil.validateToken(token)) {
            return Optional.empty();
        }
        String email = jwtUtil.extractEmail(token);
        return userRepository.findByEmail(email);
    }

    // =========================================================
    //  GET /api/jobs/search?query=java+developer&location=pune
    // =========================================================
    @GetMapping("/search")
    public ResponseEntity<?> searchJobs(@RequestParam String query,
                                        @RequestParam(required = false) String location,
                                        HttpServletRequest request) {
        Optional<User> userOpt = getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing token");
        }

        // Step 1: Search in local DB cache
        List<Job> localResults = jobRepository.findByTitleContainingIgnoreCaseOrCompanyContainingIgnoreCase(query, query);

        
        // Step 2: TODO — Add AI or external API job fetching (Naukri, Jooble, etc.)
        // For now, simulate a few AI-fetched jobs
        List<Map<String, Object>> externalJobs = new ArrayList<>();

        Map<String, Object> sampleJob = new HashMap<>();
        sampleJob.put("title", "Java Developer - Remote");
        sampleJob.put("company", "TechCorp Pvt Ltd");
        sampleJob.put("location", location != null ? location : "Pune");
        sampleJob.put("source", "AI Aggregator");
        sampleJob.put("applyLink", "https://naukri.com/job/java123");
        sampleJob.put("description", "Looking for Java Developer with Spring Boot experience.");
        externalJobs.add(sampleJob);

        Map<String, Object> response = new HashMap<>();
        response.put("localResults", localResults);
        response.put("externalResults", externalJobs);
        response.put("total", localResults.size() + externalJobs.size());

        return ResponseEntity.ok(response);
    }

    // =========================================================
    //  GET /api/jobs/{id} → Get detailed job info
    // =========================================================
    @GetMapping("/details/{id}")
    public ResponseEntity<?> getJobById(@PathVariable Long id, HttpServletRequest request) {
        Optional<User> userOpt = getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing token");
        }

        Job job = jobRepository.findById(id).orElse(null);
        if (job == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Job not found");
        }

        return ResponseEntity.ok(job);
    }

    // =========================================================
    //  POST /api/jobs/save → Save fetched job to local DB
    // =========================================================
    @PostMapping("/save")
    public ResponseEntity<?> saveJob(@RequestBody Job jobData, HttpServletRequest request) {
        Optional<User> userOpt = getAuthenticatedUser(request);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or missing token");
        }

        // Avoid duplicates using external_id + source
        if (jobData.getExternalId() != null && jobData.getSource() != null) {
            Optional<Job> existing = jobRepository.findByExternalIdAndSource(jobData.getExternalId(), jobData.getSource());
            if (existing.isPresent()) {
                return ResponseEntity.ok("Job already exists in local DB");
            }
        }

        jobRepository.save(jobData);
        return ResponseEntity.ok("Job saved successfully to local cache");
    }
}

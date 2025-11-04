package com.jobportal.service;

import com.jobportal.model.AppliedJob;
import com.jobportal.repository.AppliedJobRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AppliedJobService {

    private final AppliedJobRepository appliedJobRepository;

    public AppliedJobService(AppliedJobRepository appliedJobRepository) {
        this.appliedJobRepository = appliedJobRepository;
    }

    // Mark job as applied
    public AppliedJob applyJob(Long userId, AppliedJob job) {
        job.setUserId(userId);
        return appliedJobRepository.save(job);
    }

    // Get all applied jobs for user
    public List<AppliedJob> getUserAppliedJobs(Long userId) {
        return appliedJobRepository.findByUserId(userId);
    }

    // Update job status
    public Optional<AppliedJob> updateStatus(Long id, String status) {
        return appliedJobRepository.findById(id).map(job -> {
            try {
                AppliedJob.Status newStatus = AppliedJob.Status.valueOf(status); // ✅ Convert String → Enum
                job.setStatus(newStatus);
                return appliedJobRepository.save(job);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid status: " + status + 
                    ". Allowed values: Applied, Interviewed, Rejected, Hired");
            }
        });
    }
}

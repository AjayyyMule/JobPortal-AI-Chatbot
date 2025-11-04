package com.jobportal.repository;

import com.jobportal.model.AppliedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AppliedJobRepository extends JpaRepository<AppliedJob, Long> {
    List<AppliedJob> findByUserId(Long userId);
    Optional<AppliedJob> findByIdAndUserId(Long id, Long userId);
}


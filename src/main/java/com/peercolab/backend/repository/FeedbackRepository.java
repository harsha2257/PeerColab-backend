package com.peercolab.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.peercolab.backend.entity.Feedback;

public interface FeedbackRepository extends JpaRepository<Feedback, Integer> {
}
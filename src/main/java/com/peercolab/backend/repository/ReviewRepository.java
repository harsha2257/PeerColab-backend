package com.peercolab.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.peercolab.backend.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Integer> {
}
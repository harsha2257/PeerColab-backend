package com.peercolab.backend.controller;

import com.peercolab.backend.entity.Feedback;
import com.peercolab.backend.repository.FeedbackRepository;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class FeedbackController {

    private final FeedbackRepository feedbackRepository;

    public FeedbackController(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    @GetMapping("/feedbacks")
    public List<Feedback> getFeedbacks() {
        return feedbackRepository.findAll();
    }

    @PostMapping("/feedbacks")
    public Feedback addFeedback(@RequestBody FeedbackRequest request) {

        Feedback feedback = new Feedback();

        feedback.setReview_id(request.getReview_id());
        feedback.setReviewer_id(request.getReviewer_id());
        feedback.setFeedback_text(request.getFeedback_text());
        feedback.setCreated_at(LocalDateTime.now().toString());

        return feedbackRepository.save(feedback);
    }

    @DeleteMapping("/feedbacks/{id}")
    public void deleteFeedback(@PathVariable Integer id) {
        feedbackRepository.deleteById(id);
    }
}
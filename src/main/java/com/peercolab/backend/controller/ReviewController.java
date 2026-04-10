package com.peercolab.backend.controller;

import com.peercolab.backend.dto.CreateReviewRequest;
import com.peercolab.backend.dto.MarksRequest;
import com.peercolab.backend.dto.UploadResponse;
import com.peercolab.backend.entity.Review;
import com.peercolab.backend.repository.ReviewRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@CrossOrigin(origins = "*")
public class ReviewController {

    private final ReviewRepository reviewRepository;

    public ReviewController(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    // ================= GET ALL REVIEWS =================
    @GetMapping("/reviews")
    public List<Review> getReviews() {
        return reviewRepository.findAll();
    }

    // ================= CREATE REVIEW =================
    @PostMapping("/reviews")
    public Review createReview(@RequestBody CreateReviewRequest request) {
        Review review = new Review();

        review.setSubject(request.getSubject());
        review.setGroup_name(request.getGroup_name());
        review.setReviewer_id(request.getReviewer_id());
        review.setTeacher_id(request.getTeacher_id());
        review.setStart_date(request.getStart_date());
        review.setEnd_date(request.getEnd_date());

        review.setStatus("Pending");
        review.setMarks(0);
        review.setFile_name("");
        review.setFile_path("");
        review.setOriginal_file_name("");
        review.setSubmitted_at("");

        return reviewRepository.save(review);
    }

    // ================= UPDATE MARKS =================
    @PutMapping("/reviews/{id}/marks")
    public Review updateMarks(@PathVariable Integer id, @RequestBody MarksRequest request) {
        Optional<Review> optionalReview = reviewRepository.findById(id);

        if (optionalReview.isPresent()) {
            Review review = optionalReview.get();
            review.setMarks(request.getMarks());
            return reviewRepository.save(review);
        }

        return null;
    }

    // ================= UPLOAD REVIEW FILE =================
    @PostMapping("/reviews/{id}/upload")
    public UploadResponse uploadFile(
            @PathVariable Integer id,
            @RequestParam("file") MultipartFile file
    ) {
        try {
            String projectPath = System.getProperty("user.dir");
            File uploadDir = new File(projectPath, "uploads");

            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            String safeOriginalName = file.getOriginalFilename() != null
                    ? file.getOriginalFilename().replaceAll("\\s+", "_")
                    : "uploaded_file";

            String fileName = System.currentTimeMillis() + "_" + safeOriginalName;
            File destination = new File(uploadDir, fileName);

            file.transferTo(destination);

            Optional<Review> optionalReview = reviewRepository.findById(id);

            if (optionalReview.isPresent()) {
                Review review = optionalReview.get();
                review.setFile_name(fileName);
                review.setOriginal_file_name(file.getOriginalFilename());
                review.setFile_path("/files/" + fileName);
                review.setSubmitted_at(LocalDateTime.now().toString());
                review.setStatus("Completed");
                reviewRepository.save(review);
            }

            return new UploadResponse(true, fileName, "/files/" + fileName);

        } catch (Exception e) {
            e.printStackTrace();
            return new UploadResponse(false, null, null);
        }
    }

    // ================= DELETE REVIEW =================
    @DeleteMapping("/reviews/{id}")
    public Map<String, Object> deleteReview(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();

        if (reviewRepository.existsById(id)) {
            reviewRepository.deleteById(id);
            response.put("success", true);
            response.put("message", "Review deleted successfully");
        } else {
            response.put("success", false);
            response.put("message", "Review not found");
        }

        return response;
    }
}
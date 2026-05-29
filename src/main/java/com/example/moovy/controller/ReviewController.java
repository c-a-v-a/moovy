package com.example.moovy.controller;

import com.example.moovy.dto.ReviewRequest;
import com.example.moovy.dto.ReviewResponse;
import com.example.moovy.model.Review;
import com.example.moovy.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
  private final ReviewService reviewService;

  public ReviewController(ReviewService reviewService) {
    this.reviewService = reviewService;
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<String> handleGeneralError(Exception ex) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unexpected error: " + ex.getMessage());
  }

  @PostMapping
  public ResponseEntity<ReviewResponse> create(@RequestBody ReviewRequest review) {
    return new ResponseEntity<>(reviewService.addReview(review), HttpStatus.CREATED);
  }

  @GetMapping("/movie/{movieId}")
  public List<ReviewResponse> getByMovie(@PathVariable Long movieId) {
    return reviewService.getReviewsByMovie(movieId);
  }

  @PutMapping("/{id}")
  public ResponseEntity<Review> update(@PathVariable Long id, @RequestBody ReviewRequest details) {
    return ResponseEntity.ok(reviewService.updateReview(id, details));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    reviewService.deleteReview(id);

    return ResponseEntity.noContent().build();
  }
}

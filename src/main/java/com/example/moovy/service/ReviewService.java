package com.example.moovy.service;

import com.example.moovy.dto.ReviewRequest;
import com.example.moovy.dto.ReviewResponse;
import com.example.moovy.model.Movie;
import com.example.moovy.model.Review;
import com.example.moovy.model.User;
import com.example.moovy.repository.MovieRepository;
import com.example.moovy.repository.ReviewRepository;
import com.example.moovy.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewService {
  private final ReviewRepository reviewRepository;
  private final UserRepository userRepository;
  private final MovieRepository movieRepository;

  public ReviewService(ReviewRepository reviewRepository, UserRepository userRepository, MovieRepository movieRepository) {
    this.reviewRepository = reviewRepository;
    this.userRepository = userRepository;
    this.movieRepository = movieRepository;
  }

  public ReviewResponse addReview(ReviewRequest dto) {
    validateReviewRequest(dto);

    String username = SecurityContextHolder.getContext().getAuthentication().getName();
    System.out.println(username);
    User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
    Movie movie = movieRepository.findById(dto.movieId()).orElseThrow(() -> new RuntimeException("Movie not found"));

    Review review = new Review();
    review.setTitle(dto.title());
    review.setReviewText(dto.reviewText());
    review.setScore(dto.score());
    review.setMovie(movie);
    review.setUser(user);

    if (reviewRepository.existsByMovieIdAndUserId(
        review.getMovie().getId(),
        review.getUser().getId())) {
      throw new IllegalStateException("User has already reviewed this movie.");
    }

    return mapToResponse(reviewRepository.save(review));
  }

  public List<ReviewResponse> getReviewsByMovie(Long movieId) {
    return reviewRepository.findByMovieId(movieId).stream()
        .map(this::mapToResponse)
        .toList();
  }

  public Review updateReview(Long id, ReviewRequest dto) {
    validateReviewRequest(dto);

    Review existing = reviewRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Review not found"));

    String username = SecurityContextHolder.getContext().getAuthentication().getName();

    if (!existing.getUser().getUsername().equals(username)) {
      throw new RuntimeException("You are not authorized to edit this post");
    }

    existing.setTitle(dto.title());
    existing.setReviewText(dto.reviewText());
    existing.setScore(dto.score());

    return reviewRepository.save(existing);
  }

  public void deleteReview(Long id) {
    Review existing = reviewRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Review not found"));

    String username = SecurityContextHolder.getContext().getAuthentication().getName();

    if (!existing.getUser().getUsername().equals(username)) {
      throw new RuntimeException("You are not authorized to edit this review");
    }

    reviewRepository.deleteById(id);
  }

  private ReviewResponse mapToResponse(Review review) {
    return new ReviewResponse(
        review.getTitle(),
        review.getReviewText(),
        review.getScore(),
        review.getUser().getUsername()
    );
  }

  private void validateReviewRequest(ReviewRequest dto) {
    if (dto.title().isEmpty()) {
      throw new IllegalArgumentException("Title cannot be empty");
    }
    if (dto.reviewText().isEmpty()) {
      throw new IllegalArgumentException("Review text cannot be empty");
    }
    if (dto.score() < 1 || dto.score() > 10) {
      throw new IllegalArgumentException("Score must be between 1 and 10");
    }
  }
}
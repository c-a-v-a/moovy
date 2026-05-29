package com.example.moovy.service;


import com.example.moovy.dto.ReviewRequest;
import com.example.moovy.dto.ReviewResponse;
import com.example.moovy.model.Movie;
import com.example.moovy.model.Review;
import com.example.moovy.model.User;
import com.example.moovy.repository.MovieRepository;
import com.example.moovy.repository.ReviewRepository;
import com.example.moovy.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

  @Mock private ReviewRepository reviewRepository;
  @Mock private UserRepository userRepository;
  @Mock private MovieRepository movieRepository;
  @Mock private Authentication authentication;
  @Mock private SecurityContext securityContext;

  @InjectMocks private ReviewService reviewService;

  private User mockUser;
  private Movie mockMovie;
  private ReviewRequest sampleDto;

  @BeforeEach
  void setUp() {
    SecurityContextHolder.setContext(securityContext);

    mockUser = new User();
    mockUser.setId(1L);
    mockUser.setUsername("testUser");

    mockMovie = new Movie();
    mockMovie.setId(10L);

    sampleDto = new ReviewRequest("Title", "Text", 10, 10L);
  }

  private void mockLoggedUser(String username) {
    when(securityContext.getAuthentication()).thenReturn(authentication);
    when(authentication.getName()).thenReturn(username);
  }

  // --- ADD REVIEW TESTS ---

  @Test
  void addReview_Success() {
    mockLoggedUser("testUser");

    when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(mockUser));
    when(movieRepository.findById(10L)).thenReturn(Optional.of(mockMovie));
    when(reviewRepository.existsByMovieIdAndUserId(10L, 1L)).thenReturn(false);
    when(reviewRepository.save(any(Review.class))).thenAnswer(invocation -> invocation.getArgument(0));

    ReviewResponse response = reviewService.addReview(sampleDto);

    assertNotNull(response);
    assertEquals("testUser", response.username());
    verify(reviewRepository).save(any(Review.class));
  }

  @Test
  void addReview_UserNotFound() {
    mockLoggedUser("testUser");

    when(userRepository.findByUsername("testUser")).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> reviewService.addReview(sampleDto), "User not found");
  }

  @Test
  void addReview_MovieNotFound() {
    mockLoggedUser("testUser");

    when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(mockUser));
    when(movieRepository.findById(10L)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> reviewService.addReview(sampleDto), "Movie not found");
  }

  @Test
  void addReview_AlreadyExists() {
    mockLoggedUser("testUser");

    when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(mockUser));
    when(movieRepository.findById(10L)).thenReturn(Optional.of(mockMovie));
    when(reviewRepository.existsByMovieIdAndUserId(10L, 1L)).thenReturn(true);

    assertThrows(IllegalStateException.class, () -> reviewService.addReview(sampleDto));
  }

  // --- GET REVIEW TESTS ---

  @Test
  void getReviewsByMovie_ReturnsDtos() {
    Review r = new Review();
    r.setUser(mockUser);
    r.setTitle("Review Title");

    when(reviewRepository.findByMovieId(10L)).thenReturn(List.of(r));

    List<ReviewResponse> result = reviewService.getReviewsByMovie(10L);

    assertFalse(result.isEmpty());
    assertEquals("Review Title", result.get(0).title());
  }

  // --- UPDATE REVIEW TESTS ---

  @Test
  void updateReview_Success() {
    mockLoggedUser("testUser");

    Review existing = new Review();
    existing.setUser(mockUser);

    when(reviewRepository.findById(1L)).thenReturn(Optional.of(existing));
    when(reviewRepository.save(any(Review.class))).thenAnswer(i -> i.getArgument(0));

    Review result = reviewService.updateReview(1L, sampleDto);

    assertEquals("Title", result.getTitle());
    verify(reviewRepository).save(existing);
  }

  @Test
  void updateReview_NotFound() {
    when(reviewRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> reviewService.updateReview(1L, sampleDto), "Review not found");
  }

  @Test
  void updateReview_NotAuthorized() {
    mockLoggedUser("testUser");

    User otherUser = new User();
    otherUser.setUsername("intruder");

    Review existing = new Review();
    existing.setUser(otherUser);

    when(reviewRepository.findById(1L)).thenReturn(Optional.of(existing));

    assertThrows(RuntimeException.class, () -> reviewService.updateReview(1L, sampleDto), "You are not authorized");
  }

  // --- DELETE REVIEW TESTS ---

  @Test
  void deleteReview_Success() {
    mockLoggedUser("testUser");

    Review existing = new Review();
    existing.setUser(mockUser);

    when(reviewRepository.findById(1L)).thenReturn(Optional.of(existing));

    reviewService.deleteReview(1L);

    verify(reviewRepository).deleteById(1L);
  }

  @Test
  void deleteReview_NotFound() {
    when(reviewRepository.findById(1L)).thenReturn(Optional.empty());

    assertThrows(RuntimeException.class, () -> reviewService.deleteReview(1L), "Review not found");
  }

  @Test
  void deleteReview_NotAuthorized() {
    mockLoggedUser("testUser");

    User otherUser = new User();
    otherUser.setUsername("intruder");

    Review existing = new Review();
    existing.setUser(otherUser);

    when(reviewRepository.findById(1L)).thenReturn(Optional.of(existing));

    assertThrows(RuntimeException.class, () -> reviewService.deleteReview(1L), "You are not authorized");
    verify(reviewRepository, never()).deleteById(anyLong());
  }

  @Test
  void addReview_ShouldThrowException_WhenTitleIsEmpty() {
    // Arrange
    ReviewRequest badDto = new ReviewRequest("", "This is a valid review text.", 8, 10L);
    // Note: No need to mock user or movie repos because validation happens first!

    // Act & Assert
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
        reviewService.addReview(badDto)
    );
    assertEquals("Title cannot be empty", ex.getMessage());
    verify(reviewRepository, never()).save(any());
  }

  @Test
  void addReview_ShouldThrowException_WhenTextIsEmpty() {
    // Arrange
    ReviewRequest badDto = new ReviewRequest("Great Movie", "", 8, 10L);

    // Act & Assert
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
        reviewService.addReview(badDto)
    );
    assertEquals("Review text cannot be empty", ex.getMessage());
    verify(reviewRepository, never()).save(any());
  }

  @Test
  void addReview_ShouldThrowException_WhenScoreIsTooLow() {
    // Arrange
    ReviewRequest badDto = new ReviewRequest("Great Movie", "Valid text content", 0, 10L);

    // Act & Assert
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
        reviewService.addReview(badDto)
    );
    assertEquals("Score must be between 1 and 10", ex.getMessage());
  }

  @Test
  void addReview_ShouldThrowException_WhenScoreIsTooHigh() {
    // Arrange
    ReviewRequest badDto = new ReviewRequest("Great Movie", "Valid text content", 11, 10L);

    // Act & Assert
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
        reviewService.addReview(badDto)
    );
    assertEquals("Score must be between 1 and 10", ex.getMessage());
  }
}


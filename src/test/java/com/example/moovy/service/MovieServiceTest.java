package com.example.moovy.service;

import com.example.moovy.model.Movie;
import com.example.moovy.model.MovieGenre;
import com.example.moovy.model.Review;
import com.example.moovy.repository.MovieRepository;
import com.example.moovy.repository.ReviewRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MovieServiceTest {

  @Mock
  private MovieRepository movieRepository;

  @Mock
  private ReviewRepository reviewRepository;

  @InjectMocks
  private MovieService movieService;

  private Movie sampleMovie;

  @BeforeEach
  void setUp() {
    sampleMovie = new Movie();
    sampleMovie.setId(1L);
    sampleMovie.setTitle("Inception");
    sampleMovie.setDirector("Christopher Nolan");
    sampleMovie.setGenre(MovieGenre.SCI_FI);
  }

  @Test
  void getMovieById_ShouldReturnMovie_WhenIdExists() {
    // Arrange
    when(movieRepository.findById(1L)).thenReturn(Optional.of(sampleMovie));

    // Act
    Movie result = movieService.getMovieById(1L);

    // Assert
    assertNotNull(result);
    assertEquals("Inception", result.getTitle());
    verify(movieRepository, times(1)).findById(1L);
  }

  @Test
  void getMovieById_ShouldThrowException_WhenIdDoesNotExist() {
    // Arrange
    when(movieRepository.findById(99L)).thenReturn(Optional.empty());

    // Act & Assert
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      movieService.getMovieById(99L);
    });

    assertTrue(exception.getMessage().contains("Movie not found"));
  }

  @Test
  void getAverageRating_ShouldCalculateCorrectAverage() {
    // Arrange
    Review r1 = new Review(); r1.setScore(8);
    Review r2 = new Review(); r2.setScore(10);
    List<Review> reviews = Arrays.asList(r1, r2);

    when(reviewRepository.findByMovieId(1L)).thenReturn(reviews);

    // Act
    Double average = movieService.getAverageRating(1L);

    // Assert
    assertEquals(9.0, average);
  }

  @Test
  void getAverageRating_ShouldReturnZero_WhenNoReviewsExist() {
    // Arrange
    when(reviewRepository.findByMovieId(1L)).thenReturn(List.of());

    // Act
    Double average = movieService.getAverageRating(1L);

    // Assert
    assertEquals(0.0, average);
  }

  @Test
  void saveMovie_ShouldThrowException_WhenTitleIsEmpty() {
    // Arrange
    Movie movie = new Movie();
    movie.setTitle(""); // Invalid
    movie.setDirector("Christopher Nolan");
    movie.setGenre(MovieGenre.SCI_FI);

    // Act & Assert
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
        movieService.saveMovie(movie)
    );
    assertEquals("Title cannot be empty", ex.getMessage());
    verify(movieRepository, never()).save(any());
  }

  @Test
  void saveMovie_ShouldThrowException_WhenDirectorIsEmpty() {
    // Arrange
    Movie movie = new Movie();
    movie.setTitle("Inception");
    movie.setDirector(""); // Invalid
    movie.setGenre(MovieGenre.SCI_FI);

    // Act & Assert
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
        movieService.saveMovie(movie)
    );
    assertEquals("Director cannot be empty", ex.getMessage());
    verify(movieRepository, never()).save(any());
  }

  @Test
  void saveMovie_ShouldThrowException_WhenGenreIsNull() {
    // Arrange
    Movie movie = new Movie();
    movie.setTitle("Inception");
    movie.setDirector("Christopher Nolan");
    movie.setGenre(null); // Invalid

    // Act & Assert
    IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
        movieService.saveMovie(movie)
    );
    assertEquals("Genre cannot be empty", ex.getMessage());
    verify(movieRepository, never()).save(any());
  }
}

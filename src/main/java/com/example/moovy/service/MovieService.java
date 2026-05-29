package com.example.moovy.service;

import com.example.moovy.model.Movie;
import com.example.moovy.model.Review;
import com.example.moovy.repository.MovieRepository;
import com.example.moovy.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MovieService {

  private final MovieRepository movieRepository;
  private final ReviewRepository reviewRepository;

  public MovieService(MovieRepository movieRepository, ReviewRepository reviewRepository) {
    this.movieRepository = movieRepository;
    this.reviewRepository = reviewRepository;
  }

  public List<Movie> getAllMovies() {
    return movieRepository.findAll();
  }

  public Movie getMovieById(Long id) {
    return movieRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("Movie not found with id: " + id));
  }

  public Movie saveMovie(Movie movie) {
    validateMovie(movie);

    return movieRepository.save(movie);
  }

  public Double getAverageRating(Long movieId) {
    List<Review> reviews = reviewRepository.findByMovieId(movieId);

    return reviews.stream()
        .mapToInt(Review::getScore)
        .average()
        .orElse(0.0);
  }

  private void validateMovie(Movie movie) {
    if (movie.getTitle().isEmpty() || movie.getTitle() == null) {
      throw new IllegalArgumentException("Title cannot be empty");
    }
    if (movie.getDirector().isEmpty() || movie.getDirector() == null) {
      throw new IllegalArgumentException("Director cannot be empty");
    }
    if (movie.getGenre() == null) {
      throw new IllegalArgumentException("Genre cannot be empty");
    }
  }
}

package com.example.moovy.controller;

import com.example.moovy.model.Movie;
import com.example.moovy.service.MovieService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
public class MovieController {

  private final MovieService movieService;

  public MovieController(MovieService movieService) {
    this.movieService = movieService;
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<String> handleGeneralError(Exception ex) {
    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Unexpected error: " + ex.getMessage());
  }

  @GetMapping
  public List<Movie> getAll() {
    return movieService.getAllMovies();
  }

  @GetMapping("/{id}")
  public ResponseEntity<Movie> getById(@PathVariable Long id) {
    return ResponseEntity.ok(movieService.getMovieById(id));
  }

  @PreAuthorize("hasAuthority('ADMIN')")
  @PostMapping
  public ResponseEntity<Movie> create(@RequestBody Movie movie) {
    return new ResponseEntity<>(movieService.saveMovie(movie), HttpStatus.CREATED);
  }

  @GetMapping("/{id}/rating")
  public ResponseEntity<Double> getAverageRating(@PathVariable Long id) {
    return ResponseEntity.ok(movieService.getAverageRating(id));
  }
}
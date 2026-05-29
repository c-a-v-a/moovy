package com.example.moovy.repository;

import com.example.moovy.model.Movie;
import com.example.moovy.model.MovieGenre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {

  List<Movie> findByGenre(MovieGenre genre);

  List<Movie> findByTitleContainingIgnoreCase(String title);
}

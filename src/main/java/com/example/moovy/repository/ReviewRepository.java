package com.example.moovy.repository;

import com.example.moovy.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

  boolean existsByMovieIdAndUserId(Long movieId, Long userId);

  List<Review> findByMovieId(Long movieId);

  List<Review> findByUserId(Long userId);
}
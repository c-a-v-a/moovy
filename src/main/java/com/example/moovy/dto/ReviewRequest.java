package com.example.moovy.dto;

public record ReviewRequest(
  String title,
  String reviewText,
  int score,
  Long movieId
) {}

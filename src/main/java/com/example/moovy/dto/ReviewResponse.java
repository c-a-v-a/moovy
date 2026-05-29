package com.example.moovy.dto;

public record ReviewResponse(
  String title,
  String reviewText,
  int score,
  String username
) {}

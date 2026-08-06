package com.ratingservice.ratingservice.service;

import com.ratingservice.ratingservice.Entity.Rating;

import java.util.List;

public interface RatingService {
   Rating CreateRating(Rating rating);

   List<Rating> getRatings(String userId);

   List<Rating> getRatingsByuserId(String userId);

   List<Rating> getRatingsByhotelId(String userName);

}

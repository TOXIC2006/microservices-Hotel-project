package com.ratingservice.ratingservice.service;

import com.ratingservice.ratingservice.Entity.Rating;
import com.ratingservice.ratingservice.Repo.RatingRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Ratingserciveimpl implements RatingService {

    @Autowired
    RatingRepo ratingRepo;


    @Override
    public Rating CreateRating(Rating rating) {
        return ratingRepo.save(rating);
    }

    @Override
    public List<Rating> getRatings(String userId) {
        return  ratingRepo.findAll();
    }

    @Override
    public List<Rating> getRatingsByuserId(String userId) {
        return  ratingRepo.getRatingByUserId(userId);
    }

    @Override
    public List<Rating> getRatingsByhotelId(String hotelId) {
        return ratingRepo.getRatingsByHotelId(hotelId);
    }
}

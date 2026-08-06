package com.ratingservice.ratingservice.Repo;

import com.ratingservice.ratingservice.Entity.Rating;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public  interface RatingRepo extends MongoRepository<Rating,String> {

    List<Rating> getRatingsByHotelId(String hotelId);
    List<Rating>  getRatingByUserId( String userName);
}

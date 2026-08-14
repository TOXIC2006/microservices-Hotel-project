package com.hotel_service.hotel_service.service;

import com.hotel_service.hotel_service.Entity.Hotel;
import com.hotel_service.hotel_service.Repository.HotelRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.hotel_service.hotel_service.exception.ResourceNotFoundException;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class hotelServiceImpl implements hotelService {


    @Autowired
    HotelRepo hotelRepo;


    @Override

    @Cacheable(value = "hotel_service" ,key = "#id")
    public Hotel findByHotel_id(String id) {
        return hotelRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + id));
    }

    @Override
    @CachePut(value = "hotel_service", key = "#result.hotel_id")
    public Hotel Create(Hotel hotel) {
         String hotel_id=UUID.randomUUID().toString();
         hotel.setHotel_id(hotel_id);
          return hotelRepo.save(hotel);
    }

    @Override
    @CacheEvict(value = "hotel_service", key = "#id")
    public Hotel Update(Hotel hotel, String id) {
        return hotelRepo.findById(id).map(existing -> {
              existing.setHotel_id(id);
              existing.setHotel_address(hotel.getHotel_address());
              existing.setHotel_name(hotel.getHotel_name());
              existing.setAbout(hotel.getAbout());
               return hotelRepo.save(existing);
        }).orElse(null);
    }

    @Override
    public List<Hotel> findAll() {
         List<Hotel> hotels = hotelRepo.findAll();
         return hotels;
    }
}



    // create the hotel




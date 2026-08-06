package com.hotel_service.hotel_service.service;

import com.hotel_service.hotel_service.Entity.Hotel;
import com.hotel_service.hotel_service.Repository.HotelRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hotel_service.hotel_service.exception.ResourceNotFoundException;
import java.util.List;
import java.util.UUID;

@Service
public class hotelServiceImpl implements hotelService {


    @Autowired
    HotelRepo hotelRepo;


    @Override
    public Hotel findByHotel_id(String hotel_id) {
        return hotelRepo.findById(hotel_id)
                .orElseThrow(() -> new ResourceNotFoundException("Hotel not found with id: " + hotel_id));
    }

    @Override
    public Hotel Create(Hotel hotel) {
         String hotel_id=UUID.randomUUID().toString();
         hotel.setHotel_id(hotel_id);
          return hotelRepo.save(hotel);
    }

    @Override
    public List<Hotel> findAll() {
        List<Hotel> hotels = hotelRepo.findAll();
        if (hotels.isEmpty()) {
            throw new ResourceNotFoundException("Currently no Hotels found!");
        }
        return hotels;
    }

    // create the hotel


}

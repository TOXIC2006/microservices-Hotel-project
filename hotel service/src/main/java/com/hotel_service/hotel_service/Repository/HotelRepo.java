package com.hotel_service.hotel_service.Repository;

import com.hotel_service.hotel_service.Entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface HotelRepo extends JpaRepository<Hotel, String> {
    // findById(String id) is inherited from JpaRepository
}


package com.hotel_service.hotel_service.service;

import com.hotel_service.hotel_service.Entity.Hotel;

import java.util.List;

public interface hotelService  {

     Hotel findByHotel_id(String hotel_id);
      Hotel Create(Hotel hotel);
      Hotel Update(Hotel hotel , String hotel_id);


      List<Hotel> findAll();
}

package com.hotel_service.hotel_service.Controller;


import com.hotel_service.hotel_service.Entity.Hotel;
import com.hotel_service.hotel_service.service.hotelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("Hotel")
public class HotelController {


     @Autowired
     hotelService hotelService;

    @GetMapping("Allhotel")
    public ResponseEntity<List<Hotel>> findAllHotel(){
         return  new ResponseEntity<>(hotelService.findAll(), HttpStatus.OK);
    }

    @GetMapping("one/{id}")
    public ResponseEntity<Hotel> findById(@PathVariable String id){
        return new ResponseEntity<>(hotelService.findByHotel_id(id), HttpStatus.OK);
    }


    @PostMapping("Create")
     public  ResponseEntity<?> createHotel(@RequestBody Hotel hotel){

         return new ResponseEntity<>(hotelService.Create(hotel),HttpStatus.CREATED);
    }
}

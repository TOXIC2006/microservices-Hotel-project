package com.ratingservice.ratingservice.Controller;

import com.ratingservice.ratingservice.Entity.Rating;
import com.ratingservice.ratingservice.service.Ratingserciveimpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping("Rating")
public class ratingController {

    @Autowired
    Ratingserciveimpl ratingServiceimpl;




     @GetMapping("{userid}")
      public ResponseEntity<List<Rating>>  getallRating(@PathVariable String userid) {

           if( ratingServiceimpl.getRatings(userid).size()==0){
                return ResponseEntity.notFound().build();
           }else{
                return ResponseEntity.ok().body(ratingServiceimpl.getRatings(userid));
           }

     }

     @PostMapping("createrating")
    public ResponseEntity<?>  createrating(@RequestBody Rating ratings) {
          return  new ResponseEntity<>( ratingServiceimpl.CreateRating(ratings), HttpStatus.CREATED);
     }
    @GetMapping("getRatingbyuserid/{id}")
     public ResponseEntity<?> getRatingbyid(@PathVariable String id) {
          return  new ResponseEntity<>(ratingServiceimpl.getRatingsByuserId(id), HttpStatus.OK);
    }

    @GetMapping("getRatingByHotelId/{id}")
    public ResponseEntity<?> getRatingbyHotelid(@PathVariable String id) {
         return  new ResponseEntity<>(ratingServiceimpl.getRatingsByhotelId(id), HttpStatus.OK);
    }
}

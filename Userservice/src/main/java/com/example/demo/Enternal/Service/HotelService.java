package com.example.demo.Enternal.Service;

import com.example.demo.entity.Hotel;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "HOTELSERVICE")
public interface HotelService {
    // just like  the controller
    @GetMapping("Hotel/one/{id}")
    Hotel getHotel(@PathVariable String id);
}

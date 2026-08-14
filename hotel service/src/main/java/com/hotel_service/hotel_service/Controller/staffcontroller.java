package com.hotel_service.hotel_service.Controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class staffcontroller {

    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("staff")
    public ResponseEntity<Map<String, Integer>> staff() {
        Map<String, Integer> map = new HashMap<>();
        map.put("ram", 15793);
        map.put("sham", 1723);
        return new ResponseEntity<>(map, HttpStatus.OK);
    }
}

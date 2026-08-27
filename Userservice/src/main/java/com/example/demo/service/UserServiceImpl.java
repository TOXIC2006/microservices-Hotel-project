package com.example.demo.service;

import com.example.demo.Enternal.Service.HotelService;
import com.example.demo.entity.Hotel;
import com.example.demo.entity.Rating;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.logging.Logger;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private HotelService hotelService;

    private Logger logger = Logger.getLogger(String.valueOf(UserServiceImpl.class));
    @Override
    public User save(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User details are required");
        }
        if (user.getEmail() == null || user.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        return userRepository.save(user);
    }

    @Override
    public List<User> findAll() {

        return userRepository.findAll();
    }

    @Override
    public User getUserById(String id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Resource not found on server with id: " + id));

        Rating[] ratingsOfUser = restTemplate.getForObject(
                "http://RATING-SERVICE/Rating/" + user.getUserId(),
                Rating[].class);

        List<Rating> ratings = Arrays.asList(ratingsOfUser);

        List<Rating> ratingList = ratings.stream()
                .map(rating -> {
//
//                    Hotel response = restTemplate.getForObject(
//                            "http://HOTELSERVICE/Hotel/one/" + rating.getHotelId(),
//                            Hotel.class);
//hotel service
                    Hotel hotel = hotelService.getHotel(rating.getHotelId());


                    rating.setHotel(hotel);

                    return rating;
                })
                .collect(Collectors.toList());

        user.setRatings(ratingList);

        return user;
    }

    @Override
    public User deleteUserById(String id) {
        User user = getUserById(id);
        userRepository.delete(user);
        return user;
    }

    @Override
    public User updateUser(User user, String id) {
        if (user == null) {
            throw new IllegalArgumentException("User details are required");
        }
        User existingUser = getUserById(id);
        existingUser.setName(user.getName());
        existingUser.setEmail(user.getEmail());
        existingUser.setAbout(user.getAbout());
        return userRepository.save(existingUser);
    }
}

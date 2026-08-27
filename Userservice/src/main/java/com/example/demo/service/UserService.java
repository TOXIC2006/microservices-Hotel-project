package com.example.demo.service;

import com.example.demo.entity.User;
import java.util.List;

public interface UserService {

    User save(User user);

    List<User> findAll();

    User getUserById(String id);

    User deleteUserById(String id);

    User updateUser(User user, String id);
}

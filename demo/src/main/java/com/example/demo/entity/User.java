package com.example.demo.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "Users")
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "userid")
    private String userId;

    @Column(name = "name")
    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 30)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(regexp = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$",
            message = "Invalid email format")
    @Column(name = "email")
    private String email;

    @Column(name = "about")
    @NotBlank(message = "About is required")
    private String about;

    @Transient// not saved in the database
    private List<Rating> ratings;
}

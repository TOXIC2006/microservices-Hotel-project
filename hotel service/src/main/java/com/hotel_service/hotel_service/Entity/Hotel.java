package com.hotel_service.hotel_service.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name= "Hotels")
@Data
public class Hotel {

    @Id
     private  String  hotel_id;
     private  String  hotel_name;
     private  String  hotel_address;
     private  String  about;
}

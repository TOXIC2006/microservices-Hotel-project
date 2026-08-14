package com.hotel_service.hotel_service.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.io.Serializable;

@Entity
@Table(name= "Hotels")
@Data
public class Hotel implements Serializable {

    @Id
     private  String  hotel_id;
     private  String  hotel_name;
     private  String  hotel_address;
     private  String  about;
}

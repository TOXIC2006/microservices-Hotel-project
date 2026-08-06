package com.ratingservice.ratingservice.Entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "ratings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rating {
     @Id
     private String id;
     private String ratingId;
     private String userId;
     private String hotelId;
     private int rating;
      private Date date;
      private String  feedback;
}

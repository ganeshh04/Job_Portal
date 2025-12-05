package com.amexmart.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Review {
    @Id @GeneratedValue
    private Long id;

    private int rating;
    private String comment;

    @ManyToOne
    private Product product;
}

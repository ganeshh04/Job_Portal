package com.amexmart.dto;


import jakarta.validation.constraints.*;
import lombok.Data;



    @Data
    public class ProductDto {
        private Long id;

        private String name;
        private String description;
        private double price;
        private int stock;
        private Long categoryId;
        private String imageUrl;


}

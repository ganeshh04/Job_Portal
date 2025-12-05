package com.amexmart.repository;

import com.amexmart.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByNameContainingIgnoreCase(String name);

    List<Product> findByCategory_NameIgnoreCase(String category);

    List<Product> findByPriceBetween(double min, double max);

    List<Product> findByCategory_NameAndPriceBetween(
            String category, double min, double max
    );
}

package com.amexmart.service;

import com.amexmart.dto.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface ProductService {

    ProductDto createProduct(ProductDto dto);

    ProductDto updateProduct(Long id, ProductDto dto);

    void deleteProduct(Long id);

    ProductDto getProductById(Long id);

    Page<ProductDto> getAllProducts(Pageable pageable);

    List<ProductDto> searchProducts(String name);
    List<ProductDto> getByCategory(String category);
    List<ProductDto> sortProducts(String order);
    List<ProductDto> filter(double min, double max, String category);
    String uploadImage(Long id, MultipartFile file) throws IOException;

    void updateImage(Long id, String url);
}

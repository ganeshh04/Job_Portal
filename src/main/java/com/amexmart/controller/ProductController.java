package com.amexmart.controller;

import com.amexmart.dto.ProductDto;
import com.amexmart.model.Review;
import com.amexmart.service.ProductService;
import com.amexmart.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService productService;
    private final ReviewService reviewService;

    // ====================== PUBLIC ====================== //

    // Get all products with pagination
    @GetMapping
    public Page<ProductDto> getAllProducts(Pageable pageable) {
        return productService.getAllProducts(pageable);
    }

    // Get product by id
    @GetMapping("/{id}")
    public ProductDto getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    // Search by name
    @GetMapping("/search")
    public List<ProductDto> search(@RequestParam String name) {
        return productService.searchProducts(name);
    }

    // Filter by category
    @GetMapping("/category")
    public List<ProductDto> getByCategory(@RequestParam String category) {
        return productService.getByCategory(category);
    }

    // Sort by price ASC/DESC
    @GetMapping("/sort")
    public List<ProductDto> sort(@RequestParam String order) {
        return productService.sortProducts(order);
    }

    // Filter price range with optional category
    @GetMapping("/filter")
    public List<ProductDto> filter(
            @RequestParam double minPrice,
            @RequestParam double maxPrice,
            @RequestParam(required = false) String category
    ) {
        return productService.filter(minPrice, maxPrice, category);
    }

    // ====================== ADMIN ONLY ====================== //

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ProductDto> create(@Valid @RequestBody ProductDto req) {
        return ResponseEntity.ok(productService.createProduct(req));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ProductDto update(@PathVariable Long id, @Valid @RequestBody ProductDto dto) {
        return productService.updateProduct(id, dto);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("Product deleted");
    }

    // ====================== IMAGE UPLOAD ====================== //

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/upload-image/{id}")
    public ResponseEntity<String> uploadImage(@PathVariable Long id,
                                              @RequestParam("file") MultipartFile file) throws IOException {

        String url = productService.uploadImage(id, file);
        return ResponseEntity.ok(url);
    }

    // ====================== REVIEWS ====================== //

    @PostMapping("/{productId}/reviews")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public Review addReview(@PathVariable Long productId,
                            @RequestBody Review review) {
        return reviewService.addReview(productId, review);
    }

    @GetMapping("/{productId}/reviews")
    public List<Review> getReviews(@PathVariable Long productId) {
        return reviewService.getReviews(productId);
    }
}

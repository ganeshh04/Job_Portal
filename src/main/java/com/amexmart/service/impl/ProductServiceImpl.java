package com.amexmart.service.impl;

import com.amexmart.dto.ProductDto;
import com.amexmart.model.Category;
import com.amexmart.model.Product;
import com.amexmart.repository.CategoryRepository;
import com.amexmart.repository.ProductRepository;
import com.amexmart.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ModelMapper mapper;

    @Override
    public ProductDto createProduct(ProductDto dto) {

        Product product = mapper.map(dto, Product.class);

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + dto.getCategoryId()));

        product.setCategory(category);

        return mapper.map(productRepository.save(product), ProductDto.class);
    }


    @Override
    public ProductDto updateProduct(Long id, ProductDto dto) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        // Prevent overriding ID
        Long existingId = product.getId();

        // Map DTO to entity but keep ID safe
        mapper.map(dto, product);
        product.setId(existingId);

        // Update category if provided
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + dto.getCategoryId()));
            product.setCategory(category);
        }

        return mapper.map(productRepository.save(product), ProductDto.class);
    }


    @Override
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        productRepository.delete(product);
    }


    @Override
    public ProductDto getProductById(Long id) {
        return productRepository.findById(id)
                .map(p -> mapper.map(p, ProductDto.class))
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }


    @Override
    public Page<ProductDto> getAllProducts(Pageable pageable) {
        return productRepository.findAll(pageable)
                .map(product -> mapper.map(product, ProductDto.class));
    }


    @Override
    public List<ProductDto> searchProducts(String name) {
        return productRepository.findByNameContainingIgnoreCase(name)
                .stream()
                .map(p -> mapper.map(p, ProductDto.class))
                .toList();
    }


    @Override
    public List<ProductDto> getByCategory(String category) {
        return productRepository.findByCategory_NameIgnoreCase(category)
                .stream()
                .map(p -> mapper.map(p, ProductDto.class))
                .toList();
    }


    @Override
    public List<ProductDto> sortProducts(String order) {

        // prevent null pointer
        if (order == null) order = "asc";

        Sort sort = order.equalsIgnoreCase("asc") ?
                Sort.by("price").ascending() :
                Sort.by("price").descending();

        return productRepository.findAll(sort)
                .stream()
                .map(p -> mapper.map(p, ProductDto.class))
                .toList();
    }


    @Override
    public List<ProductDto> filter(double min, double max, String category) {

        List<Product> result;

        if (category == null || category.isBlank()) {
            result = productRepository.findByPriceBetween(min, max);
        } else {
            result = productRepository.findByCategory_NameAndPriceBetween(category, min, max);
        }

        return result.stream()
                .map(p -> mapper.map(p, ProductDto.class))
                .toList();
    }


    @Override
    public void updateImage(Long id, String url) {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        product.setImageUrl(url);
        productRepository.save(product);
    }

    @Override
    public String uploadImage(Long id, MultipartFile file) throws IOException {

        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        // Generate image URL (local folder example)
        String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
        String uploadDir = "uploads/";

        java.nio.file.Path path = java.nio.file.Paths.get(uploadDir + fileName);

        // Create directory if not exists
        java.nio.file.Files.createDirectories(path.getParent());

        // Save file
        java.nio.file.Files.write(path, file.getBytes());

        // Full URL for frontend
        String imageUrl = "/uploads/" + fileName;

        product.setImageUrl(imageUrl);
        productRepository.save(product);

        return imageUrl;
    }

}

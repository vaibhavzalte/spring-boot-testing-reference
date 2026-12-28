package com.uv.junit5_mockito.service;

import com.uv.junit5_mockito.entity.Product;
import com.uv.junit5_mockito.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product createProduct(Product product) {
        if (product.getPrice() < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        productRepository.findByName(product.getName()).ifPresent(p -> {
            throw new IllegalStateException("Product already exists");
        });
        if (!validateProductName(product.getName())) {
            throw new IllegalArgumentException("Invalid product name");
        }
        return productRepository.save(product);
    }

    private boolean validateProductName(String name) {
        if(name.startsWith("Prod-"))
        {
            return true;
        }
        return false;
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product updateProduct(Long id, Product updatedDetails) {
        Product existing = getProductById(id);
        existing.setName(updatedDetails.getName());
        existing.setPrice(updatedDetails.getPrice());
        existing.setQuantity(updatedDetails.getQuantity());
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        Product existing = getProductById(id);
        productRepository.delete(existing);
    }
}

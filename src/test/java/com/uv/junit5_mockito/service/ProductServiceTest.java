package com.uv.junit5_mockito.service;

import com.uv.junit5_mockito.entity.Product;
import com.uv.junit5_mockito.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    ProductService productService;

    @Test
    void createProduct(){
        Product product = new Product();
        product.setName("Test Product");
        product.setPrice(100.0);

        Mockito.when(productRepository.findByName(product.getName())).thenReturn(java.util.Optional.empty());
        Mockito.when(productRepository.save(product)).thenReturn(product);

        Product savedProduct = productService.createProduct(product);

        assertNotNull(savedProduct);
        assertEquals(product, savedProduct);
    }
}
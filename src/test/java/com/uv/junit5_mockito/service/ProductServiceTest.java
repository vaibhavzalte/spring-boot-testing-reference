package com.uv.junit5_mockito.service;

import com.uv.junit5_mockito.entity.Product;
import com.uv.junit5_mockito.repository.ProductRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    static Product product;

    @BeforeAll
    public static void setup() {
        System.out.println("Setting up ProductServiceTest -before all");
        product = new Product();
        product.setId(1L);
        product.setName("Test Product");
        product.setPrice(100.0);
    }

    @BeforeEach
    public void init(){
        System.out.println("Initializing -before each");
    }
    @AfterEach
    public void tearDown(){
        System.out.println("Tearing down -after each");
    }

    @AfterAll
    public static void tearDownDB() {
        System.out.println("Tearing down DB -after all");
    }

    @Mock
    ProductRepository productRepository;

    @InjectMocks
    ProductService productService;

    @Test
    void createProduct(){
        Mockito.when(productRepository.findByName(product.getName())).thenReturn(java.util.Optional.empty());
        Mockito.when(productRepository.save(product)).thenReturn(product);

        Product savedProduct = productService.createProduct(product);

        assertNotNull(savedProduct);
        assertEquals(product, savedProduct);
    }

    @Test
    void deleteProduct() {

        Mockito.doNothing().when(productRepository).delete(product);

        Mockito.when(productRepository.findById(1L)).thenReturn(java.util.Optional.ofNullable(product));
        productService.deleteProduct(1L);

        Mockito.verify(productRepository, Mockito.times(1)).findById(1L);
        Mockito.verify(productRepository, Mockito.times(1)).delete(product);

    }

    @Test
    void validateProductNameValid() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = ProductService.class.getDeclaredMethod("validateProductName", String.class);
        method.setAccessible(true);
        Boolean invoke = (Boolean) method.invoke(productService, "Prod-1");
        assertEquals(true, invoke);
    }

    @Test
    void validateProductNameInvalid() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = ProductService.class.getDeclaredMethod("validateProductName", String.class);
        method.setAccessible(true);
        Boolean invoke = (Boolean) method.invoke(productService, "Box");
        assertEquals(false, invoke);
    }

    @Test
    void checkRunTimeException(){
        RuntimeException runtimeException = assertThrows(RuntimeException.class, () -> {
            productService.getProductById(1L);
        });
        assertEquals("Product not found with id: 1", runtimeException.getMessage());
        Mockito.verify(productRepository, Mockito.times(1)).findById(1L);
    }

    @Test
    void createProductShouldThrowExceptionForInvalidProductName()
    {
        product.setName("Box");
        Mockito.when(productRepository.findByName(product.getName())).thenReturn(java.util.Optional.empty());
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            productService.createProduct(product);
        });
        assertEquals("Invalid product name", exception.getMessage());
//        Mockito.verify(productRepository, Mockito.times(0)).save(product);
        Mockito.verify(productRepository, Mockito.never()).save(any(Product.class));
    }
}
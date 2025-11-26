package com.example.apidemo.Springboot.tutorial.Services;

import com.example.apidemo.Springboot.tutorial.Models.Product;
import com.example.apidemo.Springboot.tutorial.Repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    private static final String PRODUCT_CACHE_PREFIX = "product:";

    // Get all products with caching
    @Cacheable(value = "products", key = "'all'")
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID with Redis caching
    public Optional<Product> getProductById(Long id) {
        String cacheKey = PRODUCT_CACHE_PREFIX + id;
        
        // Try to get from Redis cache
        Product cachedProduct = (Product) redisTemplate.opsForValue().get(cacheKey);
        if (cachedProduct != null) {
            return Optional.of(cachedProduct);
        }

        // If not in cache, get from database
        Optional<Product> product = productRepository.findById(id);
        
        // Store in Redis cache for 10 minutes
        product.ifPresent(p -> 
            redisTemplate.opsForValue().set(cacheKey, p, 10, TimeUnit.MINUTES)
        );

        return product;
    }

    // Save product and publish to Kafka
    @CacheEvict(value = "products", allEntries = true)
    public Product saveProduct(Product product) {
        Product savedProduct = productRepository.save(product);
        
        // Cache the product in Redis
        String cacheKey = PRODUCT_CACHE_PREFIX + savedProduct.getId();
        redisTemplate.opsForValue().set(cacheKey, savedProduct, 10, TimeUnit.MINUTES);
        
        // Publish event to Kafka
        kafkaProducerService.sendProductEvent("Product created: " + savedProduct.getProductName());
        
        return savedProduct;
    }

    // Update product
    @CacheEvict(value = "products", allEntries = true)
    public Product updateProduct(Long id, Product productDetails) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));

        product.setProductName(productDetails.getProductName());
        product.setProductYear(productDetails.getProductYear());
        product.setPrice(productDetails.getPrice());
        product.setUrl(productDetails.getUrl());

        Product updatedProduct = productRepository.save(product);
        
        // Update cache
        String cacheKey = PRODUCT_CACHE_PREFIX + id;
        redisTemplate.opsForValue().set(cacheKey, updatedProduct, 10, TimeUnit.MINUTES);
        
        // Publish event to Kafka
        kafkaProducerService.sendProductEvent("Product updated: " + updatedProduct.getProductName());
        
        return updatedProduct;
    }

    // Delete product
    @CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        
        productRepository.delete(product);
        
        // Remove from cache
        String cacheKey = PRODUCT_CACHE_PREFIX + id;
        redisTemplate.delete(cacheKey);
        
        // Publish event to Kafka
        kafkaProducerService.sendProductEvent("Product deleted: " + product.getProductName());
    }

    // Search by name
    @Cacheable(value = "products", key = "#productName")
    public List<Product> findByProductName(String productName) {
        return productRepository.findByProductName(productName);
    }
}

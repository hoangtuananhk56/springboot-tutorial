package com.example.apidemo.Springboot.tutorial.Repositories;

import com.example.apidemo.Springboot.tutorial.Models.Product;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByProductName(String productName);
}

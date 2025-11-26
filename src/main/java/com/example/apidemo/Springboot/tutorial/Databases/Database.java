package com.example.apidemo.Springboot.tutorial.Databases;

import com.example.apidemo.Springboot.tutorial.Models.Product;
import com.example.apidemo.Springboot.tutorial.Repositories.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class Database {
    //Logger
    private static final Logger logger = LoggerFactory.getLogger(Database.class.getName());
    @Bean
    CommandLineRunner initDatabase(ProductRepository productRepository) {
        return new CommandLineRunner() {
            @Override
            public void run(String... args) throws Exception {
                Product productA = new Product("Macbook M1", 2016, 200.0, "");
                Product productB = new Product("Macbook M2", 2020, 200.0, "");
                logger.info("insert data" + productRepository.save(productA));
                logger.info("insert data" + productRepository.save(productB));
            }
        };
    }
}

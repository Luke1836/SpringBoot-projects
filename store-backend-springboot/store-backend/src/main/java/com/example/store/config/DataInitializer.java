package com.example.store.config;

import com.example.store.entity.Product;
import com.example.store.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedProducts(ProductRepository repository) {
        return args -> {
            if (repository.count() > 0) return;

            List<Product> products = List.of(
                new Product("FW-001", "Everyday Running Shoes", "Footwear", new BigDecimal("2499.00"), 18),
                new Product("FW-002", "Classic Leather Sneakers", "Footwear", new BigDecimal("3199.00"), 2),
                new Product("FW-003", "Trail Hiking Boots", "Footwear", new BigDecimal("4599.00"), 0),
                new Product("FW-004", "Casual Slip-on Shoes", "Footwear", new BigDecimal("1799.00"), 14),
                new Product("AP-001", "Cotton Crew Neck T-Shirt", "Apparel", new BigDecimal("599.00"), 35),
                new Product("AP-002", "Slim Fit Denim Jeans", "Apparel", new BigDecimal("1899.00"), 12),
                new Product("AP-003", "Lightweight Hooded Jacket", "Apparel", new BigDecimal("2799.00"), 7),
                new Product("AP-004", "Classic Polo Shirt", "Apparel", new BigDecimal("899.00"), 21),
                new Product("HM-001", "Insulated Steel Water Bottle", "Home", new BigDecimal("499.00"), 40),
                new Product("HM-002", "Ceramic Coffee Mug Set", "Home", new BigDecimal("799.00"), 16),
                new Product("HM-003", "Cotton Bath Towel", "Home", new BigDecimal("649.00"), 9),
                new Product("HM-004", "LED Desk Lamp", "Home", new BigDecimal("1299.00"), 5)
            );
            repository.saveAll(products);
        };
    }
}

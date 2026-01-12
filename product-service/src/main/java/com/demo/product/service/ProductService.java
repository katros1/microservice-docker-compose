package com.demo.product.service;

import com.demo.product.model.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final List<Product> products = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public ProductService() {
        products.add(new Product(idCounter.getAndIncrement(), "Laptop", 
                "High-performance laptop", new BigDecimal("999.99"), 50));
        products.add(new Product(idCounter.getAndIncrement(), "Mouse", 
                "Wireless mouse", new BigDecimal("29.99"), 200));
        products.add(new Product(idCounter.getAndIncrement(), "Keyboard", 
                "Mechanical keyboard", new BigDecimal("79.99"), 150));
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products);
    }

    public Optional<Product> getProductById(Long id) {
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst();
    }

    public Product createProduct(Product product) {
        product.setId(idCounter.getAndIncrement());
        products.add(product);
        return product;
    }
}

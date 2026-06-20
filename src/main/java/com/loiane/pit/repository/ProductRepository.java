package com.loiane.pit.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.loiane.pit.model.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByPriceLessThanEqual(double price);
}

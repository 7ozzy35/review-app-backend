package com.reviewapp.repository;

// Kendi entity'miz
import com.reviewapp.entity.Product;

// Spring Data JPA - Hazır metodlar için
import org.springframework.data.jpa.repository.JpaRepository;

// Spring annotation - Bean olarak tanımlar
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	
	
}


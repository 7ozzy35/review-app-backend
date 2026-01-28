package com.reviewapp.entity;

// BigDecimal - Para ve ondalık sayılar için hassas hesaplama
import java.math.BigDecimal;
// Java'nın tarih/saat sınıfı
import java.time.LocalDateTime;

// Hibernate - Otomatik tarih ekleme için
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

// JPA (Java Persistence API) - Veritabanı işlemleri için
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
// Lombok - Otomatik getter/setter/constructor oluşturur
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Entity
@Table(name  = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder


public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 200)
    private String name;
	
	@Column(columnDefinition = "TEXT")
    private String description;
	
	@Column(length = 100)
	private String category;	
	
	@Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;
	
	@Column(precision = 3, scale = 2)
    @Builder.Default
    private BigDecimal averageRating = BigDecimal.ZERO;
	
	@Builder.Default
	private Integer reviewCount = 0;
	
	@CreationTimestamp
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    
    
}


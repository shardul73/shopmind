package com.shopmind.chat_service.repository;

import com.shopmind.chat_service.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("SELECT p FROM Product p WHERE " +
            "LOWER(p.category) LIKE LOWER(CONCAT('%', :category, '%')) " +
            "AND p.price <= :maxPrice")
    List<Product> findByCategoryAndMaxPrice(
            @Param("category") String category,
            @Param("maxPrice") Double maxPrice
    );

    @Query("SELECT p FROM Product p WHERE " +
            "LOWER(p.category) LIKE LOWER(CONCAT('%', :category, '%'))")
    List<Product> findByCategory(@Param("category") String category);

    List<Product> findByPriceLessThanEqual(Double maxPrice);

}

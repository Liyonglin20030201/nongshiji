package com.nongshiji.backend.repository;

import com.nongshiji.backend.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    Page<Product> findByStatusOrderByCreatedAtDesc(String status, Pageable pageable);

    Page<Product> findByFarmerIdOrderByCreatedAtDesc(Long farmerId, Pageable pageable);

    List<Product> findByFarmerIdOrderByCreatedAtDesc(Long farmerId);

    @Query("SELECT p FROM Product p WHERE p.status = :status AND (p.name LIKE %:keyword% OR p.description LIKE %:keyword%)")
    Page<Product> searchByKeyword(@Param("status") String status, @Param("keyword") String keyword, Pageable pageable);
}

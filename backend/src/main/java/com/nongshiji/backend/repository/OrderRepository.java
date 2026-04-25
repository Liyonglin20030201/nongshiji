package com.nongshiji.backend.repository;

import com.nongshiji.backend.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    Page<Order> findByConsumerIdOrderByCreatedAtDesc(Long consumerId, Pageable pageable);

    Page<Order> findByConsumerIdAndStatusOrderByCreatedAtDesc(Long consumerId, String status, Pageable pageable);

    @Query("SELECT o FROM Order o JOIN o.orderItems oi WHERE oi.product.farmer.id = :farmerId ORDER BY o.createdAt DESC")
    Page<Order> findByFarmerIdOrderByCreatedAtDesc(@Param("farmerId") Long farmerId, Pageable pageable);

    @Query("SELECT o FROM Order o JOIN o.orderItems oi WHERE oi.product.farmer.id = :farmerId AND o.status = :status ORDER BY o.createdAt DESC")
    Page<Order> findByFarmerIdAndStatusOrderByCreatedAtDesc(@Param("farmerId") Long farmerId, @Param("status") String status, Pageable pageable);
}

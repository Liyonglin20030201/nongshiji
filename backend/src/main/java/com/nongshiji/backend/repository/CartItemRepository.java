package com.nongshiji.backend.repository;

import com.nongshiji.backend.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByConsumerIdOrderByCreatedAtDesc(Long consumerId);

    Optional<CartItem> findByConsumerIdAndProductId(Long consumerId, Long productId);

    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.consumer.id = :consumerId")
    void deleteByConsumerId(@Param("consumerId") Long consumerId);

    @Modifying
    @Query("DELETE FROM CartItem ci WHERE ci.consumer.id = :consumerId AND ci.product.id IN :productIds")
    void deleteByConsumerIdAndProductIdIn(@Param("consumerId") Long consumerId, @Param("productIds") List<Long> productIds);
}

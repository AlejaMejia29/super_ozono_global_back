package com.superozono.backend.repository;

import com.superozono.backend.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity, Long> {

    boolean existsByPaypalOrderId(String paypalOrderId);

}
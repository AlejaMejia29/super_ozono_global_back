package com.superozono.backend.service;

import com.superozono.backend.entity.OrderEntity;
import com.superozono.backend.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public OrderEntity saveOrder(
            Integer productId,
            String productName,
            Double amount,
            String paypalOrderId
    ) {

        OrderEntity order = new OrderEntity();

        order.setProductId(productId);
        order.setProductName(productName);
        order.setAmount(amount);
        order.setPaypalOrderId(paypalOrderId);
        order.setStatus("COMPLETED");
        order.setCreatedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<OrderEntity> getOrders() {
        return orderRepository.findAll();
    }
}
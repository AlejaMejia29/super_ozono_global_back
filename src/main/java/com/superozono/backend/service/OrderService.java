package com.superozono.backend.service;

import com.superozono.backend.entity.OrderEntity;
import com.superozono.backend.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public boolean existsByPaypalOrderId(String paypalOrderId) {
        return orderRepository.existsByPaypalOrderId(paypalOrderId);
    }

    public OrderEntity saveOrder(
            List<Integer> productIds,
            String productNames,
            Double totalAmount,
            String paypalOrderId
    ) {
        OrderEntity order = new OrderEntity();

        order.setProductIds(productIds.stream()
                .map(String::valueOf)
                .collect(Collectors.joining(",")));
        order.setProductName(productNames);
        order.setAmount(totalAmount);
        order.setPaypalOrderId(paypalOrderId);
        order.setStatus("COMPLETED");
        order.setCreatedAt(LocalDateTime.now());

        return orderRepository.save(order);
    }

    public List<OrderEntity> getOrders() {
        return orderRepository.findAll();
    }
}

package com.superozono.backend.controller;

import com.superozono.backend.entity.OrderEntity;
import com.superozono.backend.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin("*")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderEntity> getOrders() {
        return orderService.getOrders();
    }
}
package com.superozono.backend.controller;

import com.superozono.backend.entity.OrderEntity;
import com.superozono.backend.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin("*")
@Tag(name = "Órdenes", description = "Historial de compras guardadas en MySQL")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    @Operation(summary = "Listar órdenes", description = "Devuelve todas las órdenes con status COMPLETED")
    public List<OrderEntity> getOrders() {
        return orderService.getOrders();
    }
}
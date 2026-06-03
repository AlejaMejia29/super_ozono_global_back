package com.superozono.backend.controller;

import com.superozono.backend.dto.CreateOrderRequest;
import com.superozono.backend.entity.OrderEntity;
import com.superozono.backend.service.OrderService;
import com.superozono.backend.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/paypal")
@CrossOrigin("*")
public class PaypalController {

    private final ProductService productService;
    private final OrderService orderService;

    public PaypalController(
            ProductService productService,
            OrderService orderService
    ) {
        this.productService = productService;
        this.orderService = orderService;
    }

    @PostMapping("/create-order")
    public Map<String, Object> createOrder(
            @RequestBody CreateOrderRequest request
    ) {

        Double amount = productService.getPrice(
                request.getProductId()
        );

        String productName = "";

        if (request.getProductId() == 1) {
            productName = "Biozono Biocida 2.0";
        }

        if (request.getProductId() == 2) {
            productName = "Biosuelos Biozono";
        }

        if (request.getProductId() == 3) {
            productName = "Bioinductor";
        }

        OrderEntity order = orderService.saveOrder(
                request.getProductId(),
                productName,
                amount,
                "TEST-" + System.currentTimeMillis()
        );

        Map<String, Object> response = new HashMap<>();

        response.put("message", "Orden creada");
        response.put("order", order);

        return response;
    }

    @GetMapping("/orders")
    public List<OrderEntity> getOrders() {

        return orderService.getOrders();
    }
    @PostMapping("/capture-order")
    public Map<String, Object> captureOrder(
            @RequestBody Map<String, String> body
    ) {

        System.out.println("CAPTURE ORDER EJECUTADO");

        String paypalOrderId = body.get("paypalOrderId");

        OrderEntity order = orderService.saveOrder(
                1,
                "Biozono Biocida 2.0",
                120000.0,
                paypalOrderId
        );

        Map<String, Object> response = new HashMap<>();

        response.put("message", "Pago capturado correctamente");
        response.put("order", order);
        response.put("status", "COMPLETED");

        return response;
    }
}
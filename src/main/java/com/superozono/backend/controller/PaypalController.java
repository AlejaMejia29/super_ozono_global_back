package com.superozono.backend.controller;

import com.superozono.backend.dto.CaptureOrderRequest;
import com.superozono.backend.dto.CreateOrderRequest;
import com.superozono.backend.dto.ProductResponse;
import com.superozono.backend.entity.OrderEntity;
import com.superozono.backend.service.OrderService;
import com.superozono.backend.service.PaypalService;
import com.superozono.backend.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/paypal")
@CrossOrigin("*")
@Tag(name = "PayPal", description = "Productos y pagos con PayPal Sandbox")
public class PaypalController {

    private static final int MAX_PRODUCTOS = 3;

    private final ProductService productService;
    private final OrderService orderService;
    private final PaypalService paypalService;

    public PaypalController(
            ProductService productService,
            OrderService orderService,
            PaypalService paypalService
    ) {
        this.productService = productService;
        this.orderService = orderService;
        this.paypalService = paypalService;
    }

    @GetMapping("/productos")
    @Operation(summary = "Listar productos", description = "Catálogo con precios calculados en backend")
    public List<ProductResponse> listarProductos() {
        return productService.listarProductos();
    }

    @GetMapping("/client-id")
    @Operation(summary = "Config PayPal", description = "Client ID público y moneda para el SDK del frontend")
    public Map<String, String> obtenerConfigPaypal() {
        return Map.of(
                "clientId", paypalService.getClientId(),
                "currency", paypalService.getCurrency()
        );
    }

    @PostMapping("/create-order")
    @Operation(summary = "Crear orden PayPal", description = "Crea la orden en PayPal. Body: { \"productIds\": [1, 2] }")
    public ResponseEntity<Map<String, Object>> createOrder(
            @RequestBody CreateOrderRequest request
    ) {
        ResponseEntity<Map<String, Object>> validacion = validarProductIds(request.obtenerProductIds());
        if (validacion != null) {
            return validacion;
        }

        List<Integer> productIds = request.obtenerProductIds();

        try {
            String paypalOrderId = paypalService.createOrder(productIds);
            double total = paypalService.calcularTotal(productIds);

            Map<String, Object> response = new HashMap<>();
            response.put("id", paypalOrderId);
            response.put("total", total);
            response.put("currency", paypalService.getCurrency());

            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                    "message", e.getMessage()
            ));
        }
    }

    @PostMapping("/capture-order")
    @Operation(summary = "Capturar pago", description = "Captura en PayPal y guarda órdenes en MySQL con status COMPLETED")
    public ResponseEntity<Map<String, Object>> captureOrder(
            @RequestBody CaptureOrderRequest request
    ) {

        String paypalOrderId = request.getPaypalOrderId();

        if (paypalOrderId == null || paypalOrderId.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "paypalOrderId es requerido"
            ));
        }

        ResponseEntity<Map<String, Object>> validacion = validarProductIds(request.obtenerProductIds());
        if (validacion != null) {
            return validacion;
        }

        List<Integer> productIds = request.obtenerProductIds();

        if (orderService.existsByPaypalOrderId(paypalOrderId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of(
                    "message", "Este pago ya fue procesado"
            ));
        }

        try {
            Map<String, Object> captureResult = paypalService.captureOrder(paypalOrderId);
            paypalService.validarMontoCapturado(captureResult, productIds);
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of(
                    "message", e.getMessage()
            ));
        }

        String productNames = productIds.stream()
                .map(productService::getNombre)
                .collect(java.util.stream.Collectors.joining(", "));
        double total = paypalService.calcularTotal(productIds);

        OrderEntity orden = orderService.saveOrder(
                productIds,
                productNames,
                total,
                paypalOrderId
        );

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Pago capturado correctamente");
        response.put("orders", List.of(orden));
        response.put("status", "COMPLETED");

        return ResponseEntity.ok(response);
    }

    private ResponseEntity<Map<String, Object>> validarProductIds(List<Integer> productIds) {
        if (productIds.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Debes seleccionar al menos un producto"
            ));
        }

        if (productIds.size() > MAX_PRODUCTOS) {
            return ResponseEntity.badRequest().body(Map.of(
                    "message", "Solo puedes seleccionar hasta 3 productos"
            ));
        }

        Set<Integer> unicos = new HashSet<>();
        for (Integer productId : productIds) {
            if (!productService.esProductoValido(productId)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Producto no válido: " + productId
                ));
            }
            if (!unicos.add(productId)) {
                return ResponseEntity.badRequest().body(Map.of(
                        "message", "Producto duplicado: " + productId
                ));
            }
        }

        return null;
    }
}

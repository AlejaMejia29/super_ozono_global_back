package com.superozono.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** IDs separados por coma cuando hay varios productos, ej: "1,2" */
    private String productIds;

    private String productName;

    /** Total de la compra (suma de todos los productos) */
    private Double amount;

    private String paypalOrderId;

    private String status;

    private LocalDateTime createdAt;
}
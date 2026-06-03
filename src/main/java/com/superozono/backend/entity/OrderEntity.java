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

    private Integer productId;

    private String productName;

    private Double amount;

    private String paypalOrderId;

    private String status;

    private LocalDateTime createdAt;
}
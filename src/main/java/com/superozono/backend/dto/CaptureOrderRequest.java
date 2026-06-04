package com.superozono.backend.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class CaptureOrderRequest {

    private String paypalOrderId;

    private Integer productId;

    private List<Integer> productIds;

    public List<Integer> obtenerProductIds() {
        if (productIds != null && !productIds.isEmpty()) {
            return productIds;
        }
        if (productId != null) {
            return List.of(productId);
        }
        return new ArrayList<>();
    }
}

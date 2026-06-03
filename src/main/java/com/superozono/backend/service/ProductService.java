package com.superozono.backend.service;

import org.springframework.stereotype.Service;

@Service
public class ProductService {

    public Double getPrice(Integer productId) {

        if (productId == 1) {
            return 120000.0;
        }

        if (productId == 2) {
            return 85000.0;
        }

        if (productId == 3) {
            return 65000.0;
        }

        return 0.0;
    }
}
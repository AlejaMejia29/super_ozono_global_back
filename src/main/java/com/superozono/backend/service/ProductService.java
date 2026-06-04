package com.superozono.backend.service;

import com.superozono.backend.dto.ProductResponse;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class ProductService {

    private static final Set<Integer> PRODUCTOS_VALIDOS = Set.of(1, 2, 3);

    public Double getPrice(Integer productId) {

        if (productId == 1) {
            return 25.0;
        }

        if (productId == 2) {
            return 30.0;
        }

        if (productId == 3) {
            return 35.0;
        }

        return null;
    }

    public String getNombre(Integer productId) {

        if (productId == 1) {
            return "Biozono Biocida 2.0";
        }

        if (productId == 2) {
            return "Biosuelos Biozono";
        }

        if (productId == 3) {
            return "Bioinductor";
        }

        return "";
    }

    public boolean esProductoValido(Integer productId) {
        return productId != null && PRODUCTOS_VALIDOS.contains(productId);
    }

    public List<ProductResponse> listarProductos() {
        return List.of(
                new ProductResponse(1, getNombre(1), getPrice(1)),
                new ProductResponse(2, getNombre(2), getPrice(2)),
                new ProductResponse(3, getNombre(3), getPrice(3))
        );
    }
}

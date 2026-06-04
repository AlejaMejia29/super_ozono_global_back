package com.superozono.backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class PaypalService {

    private static final String MONEDA = "USD";

    private final RestTemplate restTemplate;
    private final ProductService productService;

    @Value("${paypal.client.id}")
    private String clientId;

    @Value("${paypal.client.secret}")
    private String clientSecret;

    @Value("${paypal.base.url}")
    private String baseUrl;

    public PaypalService(
            RestTemplate restTemplate,
            ProductService productService
    ) {
        this.restTemplate = restTemplate;
        this.productService = productService;
    }

    public String createOrder(List<Integer> productIds) {
        String accessToken = obtenerAccessToken();
        Map<String, Object> orderBody = construirOrdenPaypal(productIds);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    baseUrl + "/v2/checkout/orders",
                    HttpMethod.POST,
                    new HttpEntity<>(orderBody, headers),
                    Map.class
            );

            Map body = response.getBody();
            if (body == null || body.get("id") == null) {
                throw new IllegalStateException("PayPal no devolvió un ID de orden");
            }

            return body.get("id").toString();
        } catch (HttpClientErrorException e) {
            throw new IllegalStateException(
                    "PayPal rechazó la orden: " + e.getResponseBodyAsString(),
                    e
            );
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> captureOrder(String paypalOrderId) {
        String accessToken = obtenerAccessToken();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(
                    baseUrl + "/v2/checkout/orders/" + paypalOrderId + "/capture",
                    HttpMethod.POST,
                    new HttpEntity<>(Map.of(), headers),
                    Map.class
            );

            Map<String, Object> body = response.getBody();
            if (body == null) {
                throw new IllegalStateException("PayPal no devolvió respuesta de captura");
            }

            String status = extraerStatusCaptura(body);
            if (!"COMPLETED".equals(status)) {
                throw new IllegalStateException(
                        "PayPal no completó el pago. Estado: " + status
                );
            }

            return body;
        } catch (HttpClientErrorException e) {
            throw new IllegalStateException(
                    "PayPal rechazó la captura: " + e.getResponseBodyAsString(),
                    e
            );
        }
    }

    public String getClientId() {
        return clientId;
    }

    public String getCurrency() {
        return MONEDA;
    }

    public double calcularTotal(List<Integer> productIds) {
        return productIds.stream()
                .mapToDouble(id -> productService.getPrice(id))
                .sum();
    }

    /** Verifica que el monto capturado en PayPal coincida con el precio del backend. */
    @SuppressWarnings("unchecked")
    public void validarMontoCapturado(Map<String, Object> captureBody, List<Integer> productIds) {
        double montoEsperado = calcularTotal(productIds);
        double montoCapturado = extraerMontoCapturado(captureBody);

        if (Math.abs(montoEsperado - montoCapturado) > 0.01) {
            throw new IllegalStateException(
                    "El monto capturado no coincide con el precio del producto"
            );
        }
    }

    @SuppressWarnings("unchecked")
    private double extraerMontoCapturado(Map<String, Object> body) {
        List<Map<String, Object>> purchaseUnits =
                (List<Map<String, Object>>) body.get("purchase_units");
        if (purchaseUnits == null || purchaseUnits.isEmpty()) {
            throw new IllegalStateException("PayPal no devolvió detalle del monto capturado");
        }

        Map<String, Object> payments =
                (Map<String, Object>) purchaseUnits.get(0).get("payments");
        if (payments == null) {
            throw new IllegalStateException("PayPal no devolvió detalle del monto capturado");
        }

        List<Map<String, Object>> captures =
                (List<Map<String, Object>>) payments.get("captures");
        if (captures == null || captures.isEmpty()) {
            throw new IllegalStateException("PayPal no devolvió detalle del monto capturado");
        }

        Map<String, Object> amount = (Map<String, Object>) captures.get(0).get("amount");
        if (amount == null || amount.get("value") == null) {
            throw new IllegalStateException("PayPal no devolvió detalle del monto capturado");
        }

        return Double.parseDouble(amount.get("value").toString());
    }

    @SuppressWarnings("unchecked")
    private String extraerStatusCaptura(Map<String, Object> body) {
        Object status = body.get("status");
        if (status != null) {
            return status.toString();
        }

        List<Map<String, Object>> purchaseUnits =
                (List<Map<String, Object>>) body.get("purchase_units");
        if (purchaseUnits == null || purchaseUnits.isEmpty()) {
            return "UNKNOWN";
        }

        Map<String, Object> payments =
                (Map<String, Object>) purchaseUnits.get(0).get("payments");
        if (payments == null) {
            return "UNKNOWN";
        }

        List<Map<String, Object>> captures =
                (List<Map<String, Object>>) payments.get("captures");
        if (captures == null || captures.isEmpty()) {
            return "UNKNOWN";
        }

        Object captureStatus = captures.get(0).get("status");
        return captureStatus != null ? captureStatus.toString() : "UNKNOWN";
    }

    private Map<String, Object> construirOrdenPaypal(List<Integer> productIds) {
        List<Map<String, Object>> items = new ArrayList<>();
        double total = 0;

        for (Integer productId : productIds) {
            double price = productService.getPrice(productId);
            total += price;

            Map<String, Object> unitAmount = new LinkedHashMap<>();
            unitAmount.put("currency_code", MONEDA);
            unitAmount.put("value", formatearMonto(price));

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", productService.getNombre(productId));
            item.put("quantity", "1");
            item.put("unit_amount", unitAmount);
            items.add(item);
        }

        String totalStr = formatearMonto(total);

        Map<String, Object> itemTotal = new LinkedHashMap<>();
        itemTotal.put("currency_code", MONEDA);
        itemTotal.put("value", totalStr);

        Map<String, Object> breakdown = new LinkedHashMap<>();
        breakdown.put("item_total", itemTotal);

        Map<String, Object> amount = new LinkedHashMap<>();
        amount.put("currency_code", MONEDA);
        amount.put("value", totalStr);
        amount.put("breakdown", breakdown);

        Map<String, Object> purchaseUnit = new LinkedHashMap<>();
        purchaseUnit.put("amount", amount);
        purchaseUnit.put("items", items);

        Map<String, Object> applicationContext = new LinkedHashMap<>();
        applicationContext.put("brand_name", "Super Ozono Global");
        applicationContext.put("shipping_preference", "NO_SHIPPING");
        applicationContext.put("user_action", "PAY_NOW");

        Map<String, Object> orderBody = new LinkedHashMap<>();
        orderBody.put("intent", "CAPTURE");
        orderBody.put("purchase_units", List.of(purchaseUnit));
        orderBody.put("application_context", applicationContext);

        return orderBody;
    }

    private String obtenerAccessToken() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        headers.setBasicAuth(clientId, clientSecret);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("grant_type", "client_credentials");

        ResponseEntity<Map> response = restTemplate.exchange(
                baseUrl + "/v1/oauth2/token",
                HttpMethod.POST,
                new HttpEntity<>(body, headers),
                Map.class
        );

        Map tokenBody = response.getBody();
        if (tokenBody == null || tokenBody.get("access_token") == null) {
            throw new IllegalStateException("No se pudo obtener token de PayPal");
        }

        return tokenBody.get("access_token").toString();
    }

    private String formatearMonto(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}

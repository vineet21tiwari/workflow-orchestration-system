package com.etherium.roaster_management.service;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class CurrencyConversionService {

    private static final String API_URL = "https://api.exchangerate-api.com/v4/latest/";

    public double convertCurrency(double amount, String fromCurrency, String toCurrency) {
        RestTemplate restTemplate = new RestTemplate();
        String url = API_URL + fromCurrency;

        Map<String, Object> response = restTemplate.getForObject(url, Map.class);
        if (response == null || !response.containsKey("rates")) {
            throw new RuntimeException("Failed to fetch exchange rates.");
        }

        Map<String, Double> rates = (Map<String, Double>) response.get("rates");
        if (!rates.containsKey(toCurrency)) {
            throw new RuntimeException("Currency not supported: " + toCurrency);
        }

        double rate = rates.get(toCurrency);
        return amount * rate;
    }
}

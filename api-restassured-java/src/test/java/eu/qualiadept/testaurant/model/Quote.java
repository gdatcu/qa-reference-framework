package eu.qualiadept.testaurant.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record Quote(
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal vat,
        BigDecimal deliveryFee,
        BigDecimal grandTotal,
        String baseCurrency,
        String currency) {
}

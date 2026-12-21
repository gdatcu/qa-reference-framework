package eu.qualiadept.testaurant.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/** A menu item. Money is BigDecimal: never compare prices as doubles. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MenuItem(
        int id,
        String name,
        String category,
        BigDecimal price,
        @JsonProperty("vat_rate") BigDecimal vatRate,
        int stock,
        @JsonProperty("price_converted") BigDecimal priceConverted) {
}

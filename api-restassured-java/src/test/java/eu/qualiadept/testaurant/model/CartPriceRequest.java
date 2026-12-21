package eu.qualiadept.testaurant.model;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record CartPriceRequest(List<CartItem> items, String deliveryMethod, String couponCode, String currency) {

    public static CartPriceRequest pickup(CartItem... items) {
        return new CartPriceRequest(List.of(items), "pickup", null, null);
    }

    public CartPriceRequest withDelivery() {
        return new CartPriceRequest(items, "delivery", couponCode, currency);
    }

    public CartPriceRequest withDeliveryMethod(String method) {
        return new CartPriceRequest(items, method, couponCode, currency);
    }

    public CartPriceRequest withCoupon(String code) {
        return new CartPriceRequest(items, deliveryMethod, code, currency);
    }

    public CartPriceRequest inCurrency(String code) {
        return new CartPriceRequest(items, deliveryMethod, couponCode, code);
    }
}

package eu.qualiadept.testaurant;

import eu.qualiadept.testaurant.support.Tags;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Isolated;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static eu.qualiadept.testaurant.support.TestaurantClient.api;
import static eu.qualiadept.testaurant.support.TestaurantClient.itemNamed;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Places a real order (one espresso, pickup, cash) in the shared practice app. Excluded by
 * default; the CI job that runs it is started by hand.
 */
@Tag(Tags.WRITES)
@Isolated
class CheckoutTest {

    @Test
    void replaying_a_checkout_with_the_same_idempotency_key_returns_the_same_order() {
        String key = "reference-framework-" + UUID.randomUUID();
        Map<String, Object> order = Map.of(
                "customerName", "Reference Framework",
                "customerPhone", "+40700000000",
                "items", List.of(Map.of("id", itemNamed("Espresso").id(), "qty", 1)),
                "paymentMethod", "cash",
                "deliveryMethod", "pickup");

        int first = api().header("Idempotency-Key", key).body(order).post("/checkout")
                .then().statusCode(200).extract().path("orderId");
        int second = api().header("Idempotency-Key", key).body(order).post("/checkout")
                .then().statusCode(200).extract().path("orderId");

        assertThat(second).as("order id on replay").isEqualTo(first);
    }
}

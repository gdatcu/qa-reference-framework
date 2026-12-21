package eu.qualiadept.testaurant;

import eu.qualiadept.testaurant.model.CartItem;
import eu.qualiadept.testaurant.model.CartPriceRequest;
import eu.qualiadept.testaurant.model.MenuItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;

import static eu.qualiadept.testaurant.support.TestaurantClient.api;
import static eu.qualiadept.testaurant.support.TestaurantClient.itemNamed;
import static eu.qualiadept.testaurant.support.TestaurantClient.price;
import static org.hamcrest.Matchers.equalTo;

/** Wrong input must be refused with a clear status and message, never priced. */
class CartValidationTest {

    @Test
    void an_empty_cart_is_refused() {
        price(new CartPriceRequest(List.of(), "pickup", null, null)).then()
                .statusCode(422).body("error", equalTo("No valid item ids"));
    }

    @ParameterizedTest(name = "item {0}, quantity {1}")
    @CsvSource({"1, 0", "1, -2", "99999, 1"})
    void an_invalid_line_is_refused(int id, int qty) {
        price(CartPriceRequest.pickup(new CartItem(id, qty))).then()
                .statusCode(422)
                .body("error", equalTo("Invalid item"))
                .body("item.id", equalTo(id))
                .body("item.qty", equalTo(qty));
    }

    @Test
    void ordering_more_than_the_stock_is_a_conflict() {
        MenuItem pizza = itemNamed("Margherita Pizza");

        price(CartPriceRequest.pickup(new CartItem(pizza.id(), pizza.stock() + 1000))).then()
                .statusCode(409)
                .body("error", equalTo("Insufficient stock"))
                .body("itemId", equalTo(pizza.id()));
    }

    @Test
    void malformed_json_is_refused() {
        api().body("{not json").post("/cart/price").then().statusCode(422);
    }

    @Test
    void a_coupon_below_its_minimum_order_is_refused_with_the_minimum() {
        CartItem oneEspresso = new CartItem(itemNamed("Espresso").id(), 1);

        price(CartPriceRequest.pickup(oneEspresso).withCoupon("SUMMER10")).then()
                .statusCode(422)
                .body("error", equalTo("Coupon conditions not met"))
                .body("minSubtotal", equalTo(50));
    }

    @Test
    void an_unknown_coupon_is_reported_as_invalid() {
        api().queryParam("code", "NO-SUCH-COUPON").get("/coupons/validate").then()
                .statusCode(200).body("valid", equalTo(false));
    }
}

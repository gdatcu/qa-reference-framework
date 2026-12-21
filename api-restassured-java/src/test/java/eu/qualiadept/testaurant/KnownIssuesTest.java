package eu.qualiadept.testaurant;

import eu.qualiadept.testaurant.model.CartItem;
import eu.qualiadept.testaurant.model.CartPriceRequest;
import eu.qualiadept.testaurant.model.MenuItem;
import eu.qualiadept.testaurant.model.Quote;
import eu.qualiadept.testaurant.support.Tags;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

import static eu.qualiadept.testaurant.support.TestaurantClient.itemNamed;
import static eu.qualiadept.testaurant.support.TestaurantClient.menu;
import static eu.qualiadept.testaurant.support.TestaurantClient.price;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Intended behaviour that the app does not have yet. These tests fail today, on purpose.
 * They are excluded from the default run and run in a separate, non-blocking CI job, so the
 * bugs stay visible. When one starts passing, the bug is fixed: remove the tag.
 */
@Tag(Tags.KNOWN_ISSUE)
class KnownIssuesTest {

    @Test
    void menu_numbers_are_json_numbers_as_the_spec_says() {
        // Today: "price": "28.00", "stock": "43", "id": "1" (strings).
        menu(Map.of("limit", 100)).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/menu.json"));
    }

    @Test
    void an_unknown_delivery_method_is_refused() {
        // Today: "drone" is accepted and priced as pickup (HTTP 200).
        CartItem pizza = new CartItem(itemNamed("Margherita Pizza").id(), 1);

        price(CartPriceRequest.pickup(pizza).withDeliveryMethod("drone")).then().statusCode(422);
    }

    @Test
    void vat_is_charged_on_the_discounted_amount() {
        // Today: VAT is calculated on the subtotal before the coupon discount.
        MenuItem pizza = itemNamed("Margherita Pizza");
        Quote quote = price(CartPriceRequest.pickup(new CartItem(pizza.id(), 2)).withCoupon("SUMMER10")).as(Quote.class);

        BigDecimal taxable = quote.subtotal().subtract(quote.discount());
        BigDecimal expectedVat = taxable.multiply(pizza.vatRate()).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
        assertThat(quote.vat()).isCloseTo(expectedVat, Offset.offset(new BigDecimal("0.01")));
    }
}

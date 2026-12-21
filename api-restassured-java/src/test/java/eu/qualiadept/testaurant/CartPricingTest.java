package eu.qualiadept.testaurant;

import eu.qualiadept.testaurant.model.CartItem;
import eu.qualiadept.testaurant.model.CartPriceRequest;
import eu.qualiadept.testaurant.model.MenuItem;
import eu.qualiadept.testaurant.model.Quote;
import eu.qualiadept.testaurant.support.ExpectedPrice;
import org.assertj.core.data.Offset;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static eu.qualiadept.testaurant.support.TestaurantClient.allMenuItems;
import static eu.qualiadept.testaurant.support.TestaurantClient.itemNamed;
import static eu.qualiadept.testaurant.support.TestaurantClient.price;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.notNullValue;

/** The server's cart quote compared with an independent calculation from the menu. */
class CartPricingTest {
    private static final Offset<BigDecimal> CENT = Offset.offset(new BigDecimal("0.01"));
    private static List<MenuItem> menu;

    @BeforeAll
    static void loadMenu() {
        menu = allMenuItems();
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource(delimiter = '|', textBlock = """
            one dish, pickup                      | Margherita Pizza:2                      | pickup
            one dish, delivery                    | Margherita Pizza:2                      | delivery
            mixed VAT rates (9% food, 19% drinks) | Caesar Salad:1, Espresso:2, Lemonade:1  | pickup
            several lines, delivery               | Carbonara Pasta:5, Margherita Pizza:2   | delivery
            """)
    void the_quote_matches_menu_prices_vat_and_delivery(String description, String cart, String method) {
        List<CartItem> items = parse(cart);
        ExpectedPrice expected = ExpectedPrice.of(menu, items, "delivery".equals(method));

        Quote quote = price(new CartPriceRequest(items, method, null, null))
                .then().statusCode(200).extract().as(Quote.class);

        assertThat(quote.subtotal()).isCloseTo(expected.subtotal(), CENT);
        assertThat(quote.vat()).isCloseTo(expected.vat(), CENT);
        assertThat(quote.deliveryFee()).isCloseTo(expected.deliveryFee(), CENT);
        assertThat(quote.discount()).isZero();
        assertThat(quote.grandTotal()).isCloseTo(expected.grandTotal(), CENT);
        assertThat(quote.baseCurrency()).isEqualTo("RON");
    }

    @Test
    void a_percent_coupon_takes_its_share_off_the_subtotal() {
        CartItem pizzas = new CartItem(itemNamed("Margherita Pizza").id(), 2);

        Quote quote = price(CartPriceRequest.pickup(pizzas).withCoupon("SUMMER10"))
                .then().statusCode(200).extract().as(Quote.class);

        assertThat(quote.discount()).isCloseTo(quote.subtotal().multiply(new BigDecimal("0.10")), CENT);
        assertThat(quote.grandTotal()).isCloseTo(
                quote.subtotal().subtract(quote.discount()).add(quote.vat()).add(quote.deliveryFee()), CENT);
    }

    @Test
    void coupon_codes_are_not_case_sensitive() {
        CartItem pizzas = new CartItem(itemNamed("Margherita Pizza").id(), 2);

        Quote upper = price(CartPriceRequest.pickup(pizzas).withCoupon("SUMMER10")).as(Quote.class);
        Quote lower = price(CartPriceRequest.pickup(pizzas).withCoupon("summer10")).as(Quote.class);

        assertThat(lower).isEqualTo(upper);
    }

    @Test
    void a_quote_in_another_currency_keeps_the_base_amounts_and_adds_converted_ones() {
        CartItem pizzas = new CartItem(itemNamed("Margherita Pizza").id(), 2);
        Quote base = price(CartPriceRequest.pickup(pizzas)).then().statusCode(200).extract().as(Quote.class);

        var euro = price(CartPriceRequest.pickup(pizzas).inCurrency("EUR")).then().statusCode(200)
                .body("grandTotal_converted", notNullValue())
                .extract();

        Quote converted = euro.as(Quote.class);
        assertThat(converted.currency()).isEqualTo("EUR");
        assertThat(converted.grandTotal()).as("base amount stays in RON").isEqualByComparingTo(base.grandTotal());
        assertThat(new BigDecimal(euro.path("grandTotal_converted").toString()))
                .isLessThan(base.grandTotal()).isPositive();
    }

    /** "Name:qty, Name:qty" -> cart lines, resolved against the live menu. */
    private static List<CartItem> parse(String cart) {
        return Arrays.stream(cart.split(","))
                .map(String::trim)
                .map(part -> part.split(":"))
                .map(p -> new CartItem(menu.stream().filter(m -> m.name().equals(p[0].trim())).findFirst()
                        .orElseThrow(() -> new IllegalStateException("No menu item " + p[0])).id(),
                        Integer.parseInt(p[1].trim())))
                .toList();
    }
}

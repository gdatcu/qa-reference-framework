package eu.qualiadept.testaurant;

import eu.qualiadept.testaurant.model.CartItem;
import eu.qualiadept.testaurant.model.CartPriceRequest;
import org.junit.jupiter.api.Test;

import static eu.qualiadept.testaurant.support.TestaurantClient.api;
import static eu.qualiadept.testaurant.support.TestaurantClient.itemNamed;
import static eu.qualiadept.testaurant.support.TestaurantClient.price;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

/** Responses must keep the shape the OpenAPI spec promises, so clients don't break. */
class ContractTest {

    @Test
    void categories_match_the_schema() {
        api().get("/categories").then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/categories.json"));
    }

    @Test
    void a_cart_quote_matches_the_schema() {
        price(CartPriceRequest.pickup(new CartItem(itemNamed("Margherita Pizza").id(), 1))).then().statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/cart-price.json"));
    }

    @Test
    void errors_have_an_error_message() {
        api().get("/orders").then().statusCode(403)
                .body(matchesJsonSchemaInClasspath("schemas/error.json"));
    }
}

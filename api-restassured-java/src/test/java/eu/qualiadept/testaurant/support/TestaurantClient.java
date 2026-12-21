package eu.qualiadept.testaurant.support;

import eu.qualiadept.testaurant.model.CartPriceRequest;
import eu.qualiadept.testaurant.model.MenuItem;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * One place that knows how to talk to the Testaurant API. Tests describe behaviour; they do not
 * build URLs or headers themselves.
 */
public final class TestaurantClient {
    private static final int TIMEOUT_MS = 15_000;

    static {
        // Request and response are printed only when an assertion fails, so passing runs stay quiet.
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    private TestaurantClient() {
    }

    public static RequestSpecification api() {
        return given().spec(new RequestSpecBuilder()
                .setBaseUri(ApiConfig.baseUrl())
                .setBasePath("/api")
                .setAccept(ContentType.JSON)
                .setContentType(ContentType.JSON)
                .setConfig(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", TIMEOUT_MS)
                        .setParam("http.socket.timeout", TIMEOUT_MS)))
                .build());
    }

    public static Response menu(Map<String, ?> query) {
        return api().queryParams(query).get("/menu");
    }

    /** The whole menu, as typed objects. */
    public static List<MenuItem> allMenuItems() {
        return menu(Map.of("limit", 100)).then().statusCode(200)
                .extract().jsonPath().getList("items", MenuItem.class);
    }

    public static MenuItem itemNamed(String name) {
        return allMenuItems().stream().filter(i -> i.name().equals(name)).findFirst()
                .orElseThrow(() -> new IllegalStateException("The menu has no item named " + name));
    }

    public static List<String> categories() {
        return api().get("/categories").then().statusCode(200)
                .extract().jsonPath().getList("categories", String.class);
    }

    public static Response price(CartPriceRequest request) {
        return api().body(request).post("/cart/price");
    }
}

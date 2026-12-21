package eu.qualiadept.testaurant;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static eu.qualiadept.testaurant.support.TestaurantClient.api;
import static org.hamcrest.Matchers.containsString;

/** Admin data must not be readable without the admin key. Only read endpoints are probed. */
class AdminAccessTest {

    @ParameterizedTest(name = "GET {0} without a key")
    @ValueSource(strings = {"/orders", "/inventory", "/rates", "/stats"})
    void admin_endpoints_refuse_requests_without_a_key(String path) {
        api().get(path).then().statusCode(403).body("error", containsString("Forbidden"));
    }

    @ParameterizedTest(name = "GET {0} with a wrong key")
    @ValueSource(strings = {"/orders", "/inventory", "/rates", "/stats"})
    void admin_endpoints_refuse_a_wrong_key(String path) {
        api().header("X-API-Key", "not-the-admin-key").get(path).then().statusCode(403);
    }
}

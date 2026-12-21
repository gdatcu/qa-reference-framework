package eu.qualiadept.testaurant;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

import static eu.qualiadept.testaurant.support.TestaurantClient.api;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;

class HealthTest {

    @Test
    void the_api_is_up_and_answers_quickly() {
        String time = api().get("/health").then()
                .statusCode(200)
                .time(lessThan(3_000L))
                .body("ok", equalTo(true))
                .extract().path("time");

        assertThat(OffsetDateTime.parse(time)).isNotNull();
    }

    @Test
    void the_slow_hook_adds_the_requested_delay() {
        long elapsed = api().queryParam("slow", 800).get("/health").then()
                .statusCode(200)
                .extract().time();

        assertThat(elapsed).as("response time with ?slow=800").isGreaterThanOrEqualTo(800L);
    }
}

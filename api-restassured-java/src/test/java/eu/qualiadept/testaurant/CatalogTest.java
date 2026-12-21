package eu.qualiadept.testaurant;

import eu.qualiadept.testaurant.model.MenuItem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static eu.qualiadept.testaurant.support.TestaurantClient.allMenuItems;
import static eu.qualiadept.testaurant.support.TestaurantClient.categories;
import static eu.qualiadept.testaurant.support.TestaurantClient.menu;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;

class CatalogTest {

    static Stream<String> categoryNames() {
        return categories().stream();
    }

    @Test
    void every_menu_item_belongs_to_a_listed_category() {
        List<String> categories = categories();
        assertThat(categories).isNotEmpty().doesNotHaveDuplicates();

        assertThat(allMenuItems()).isNotEmpty()
                .allSatisfy(item -> assertThat(categories).contains(item.category()));
    }

    @ParameterizedTest(name = "category {0}")
    @MethodSource("categoryNames")
    void filtering_by_category_returns_only_that_category(String category) {
        List<MenuItem> items = menu(Map.of("category", category, "limit", 100)).then().statusCode(200)
                .extract().jsonPath().getList("items", MenuItem.class);

        assertThat(items).isNotEmpty().allSatisfy(i -> assertThat(i.category()).isEqualTo(category));
    }

    @ParameterizedTest(name = "search \"{0}\"")
    @ValueSource(strings = {"pizza", "PIZZA", "Pizz"})
    void search_is_case_insensitive_and_matches_part_of_the_name(String query) {
        List<MenuItem> items = menu(Map.of("q", query)).then().statusCode(200)
                .extract().jsonPath().getList("items", MenuItem.class);

        assertThat(items).isNotEmpty()
                .allSatisfy(i -> assertThat(i.name()).containsIgnoringCase(query));
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"q=zzzz-no-such-dish", "category=Sushi", "page=999"})
    void a_query_without_results_returns_an_empty_list_not_an_error(String query) {
        String[] kv = query.split("=");
        menu(Map.of(kv[0], kv[1])).then().statusCode(200).body("items", empty());
    }

    @Test
    void pages_do_not_overlap_and_together_match_the_full_list() {
        List<Integer> all = allMenuItems().stream().map(MenuItem::id).toList();
        assertThat(all).as("test data: at least two pages of two").hasSizeGreaterThanOrEqualTo(4);

        List<Integer> paged = new ArrayList<>();
        for (int page = 1; page <= 2; page++) {
            paged.addAll(menu(Map.of("limit", 2, "page", page)).then().statusCode(200)
                    .extract().jsonPath().getList("items", MenuItem.class)
                    .stream().map(MenuItem::id).toList());
        }

        assertThat(paged).doesNotHaveDuplicates().containsExactlyElementsOf(all.subList(0, 4));
    }

    @Test
    void converted_prices_use_one_exchange_rate_for_every_item() {
        List<MenuItem> items = menu(Map.of("currency", "EUR", "limit", 100)).then().statusCode(200)
                .extract().jsonPath().getList("items", MenuItem.class);

        BigDecimal rate = items.get(0).priceConverted().divide(items.get(0).price(), 6, RoundingMode.HALF_UP);
        assertThat(items).allSatisfy(i -> assertThat(i.priceConverted())
                .as("%s in EUR", i.name())
                .isCloseTo(i.price().multiply(rate), org.assertj.core.data.Offset.offset(new BigDecimal("0.01"))));
    }
}

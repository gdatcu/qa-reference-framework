package eu.qualiadept.testaurant.support;

/** Where the app under test runs. Override with -DbaseUrl=... or the TESTAURANT_URL variable. */
public final class ApiConfig {
    private static final String DEFAULT_URL = "https://apps.qualiadept.eu/testaurant";

    private ApiConfig() {
    }

    public static String baseUrl() {
        String fromProperty = System.getProperty("baseUrl");
        if (fromProperty != null && !fromProperty.isBlank() && !fromProperty.startsWith("${")) {
            return fromProperty;
        }
        String fromEnv = System.getenv("TESTAURANT_URL");
        return fromEnv != null && !fromEnv.isBlank() ? fromEnv : DEFAULT_URL;
    }
}

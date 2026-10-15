package bg.sofia.uni.fmi.mjt.api.parameter;

import java.util.Objects;

public class ApiKey implements Parameter {
    private static final String URL_PARAMETER = "api_key=";

    private final String apiKey;

    private ApiKey(String apiKey) {
        validate(apiKey);
        this.apiKey = apiKey;
    }

    @Override
    public String urlParameter() {
        return URL_PARAMETER + apiKey;
    }

    public static ApiKey from(String apiKey) {
        return new ApiKey(apiKey);
    }

    private void validate(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("api_key cannot be null or empty");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ApiKey apiKey1 = (ApiKey) o;
        return Objects.equals(apiKey, apiKey1.apiKey);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(apiKey);
    }
}

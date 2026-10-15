package bg.sofia.uni.fmi.mjt.api.parameter;

import java.util.Objects;

public class RequireAllWords implements Parameter {
    private static final String URL_PARAMETER = "requireAllWords=";

    private final boolean requireAllWords;

    private RequireAllWords(boolean requireAllWords) {
        this.requireAllWords = requireAllWords;
    }

    @Override
    public String urlParameter() {
        return URL_PARAMETER + requireAllWords;
    }

    public static RequireAllWords from(boolean requireAllWords) {
        return new RequireAllWords(requireAllWords);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        RequireAllWords that = (RequireAllWords) o;
        return requireAllWords == that.requireAllWords;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(requireAllWords);
    }
}

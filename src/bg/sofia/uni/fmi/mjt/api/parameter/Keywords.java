package bg.sofia.uni.fmi.mjt.api.parameter;

import java.util.List;
import java.util.Objects;

public class Keywords implements Parameter {
    private static final String URL_PARAMETER = "query=";
    private static final Character KEYWORD_SEPARATOR = '+';

    private final List<String> keywords;

    private Keywords(List<String> keywords) {
        validateKeywords(keywords);
        this.keywords = keywords;
    }

    @Override
    public String urlParameter() {
        StringBuilder urlParameterBuilder = new StringBuilder();

        urlParameterBuilder.append(URL_PARAMETER);
        appendKeywords(urlParameterBuilder);

        return urlParameterBuilder.toString();
    }

    private void appendKeywords(StringBuilder urlParameterBuilder) {
        for (String keyword : keywords) {
            urlParameterBuilder.append(keyword);
            urlParameterBuilder.append(KEYWORD_SEPARATOR);
        }
        urlParameterBuilder.deleteCharAt(urlParameterBuilder.length() - 1);
    }

    public static Keywords from(List<String> keywords) {
        return new Keywords(keywords);
    }

    private static void validateKeywords(List<String> keywords) {
        if (keywords == null) {
            throw new IllegalArgumentException("Keywords cannot be null");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Keywords keywords1 = (Keywords) o;
        return Objects.equals(keywords, keywords1.keywords);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(keywords);
    }
}

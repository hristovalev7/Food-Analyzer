package bg.sofia.uni.fmi.mjt.api.parameter;

public class PageNumber implements Parameter {
    private static final String URL_PARAMETER = "page=";

    private final int page;

    private PageNumber(int page) {
        validatePage(page);
        this.page = page;
    }

    @Override
    public String urlParameter() {
        return URL_PARAMETER + page;
    }

    public static PageNumber from(int page) {
        return new PageNumber(page);
    }

    private static void validatePage(int page) {
        if (page < 1) {
            throw new IllegalArgumentException("Page must be a positive integer");
        }
    }
}

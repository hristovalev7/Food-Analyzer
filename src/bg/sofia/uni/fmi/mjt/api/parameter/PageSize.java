package bg.sofia.uni.fmi.mjt.api.parameter;

import java.util.Objects;

public class PageSize implements Parameter {
    private static final String URL_PARAMETER = "pageSize=";

    private final int pageSize;

    private PageSize(int pageSize) {
        validatePageSize(pageSize);
        this.pageSize = pageSize;
    }

    @Override
    public String urlParameter() {
        return URL_PARAMETER + pageSize;
    }

    public static PageSize from(int pageSize) {
        return new PageSize(pageSize);
    }

    private static void validatePageSize(int pageSize) {
        if (pageSize < 1) {
            throw new IllegalArgumentException("Page size must be greater than 0");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        PageSize pageSize1 = (PageSize) o;
        return pageSize == pageSize1.pageSize;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(pageSize);
    }
}

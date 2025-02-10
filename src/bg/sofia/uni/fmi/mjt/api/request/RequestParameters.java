package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.parameter.Keywords;
import bg.sofia.uni.fmi.mjt.api.parameter.PageNumber;
import bg.sofia.uni.fmi.mjt.api.parameter.PageSize;
import bg.sofia.uni.fmi.mjt.api.parameter.Parameter;
import bg.sofia.uni.fmi.mjt.api.parameter.RequireAllWords;

import java.util.ArrayList;
import java.util.List;

public class RequestParameters {
    private final List<Parameter> parameters;

    private final Keywords keywords;
    private final PageNumber pageNumber;
    private final PageSize pageSize;
    private final RequireAllWords requireAllWords;

    private RequestParameters(RequestParametersBuilder builder) {
        this.parameters = builder.parameters;
        this.keywords = builder.keywords;
        this.pageNumber = builder.pageNumber;
        this.pageSize = builder.pageSize;
        this.requireAllWords = builder.requireAllWords;
    }

    public static RequestParametersBuilder builder() {
        return new RequestParametersBuilder();
    }

    public List<Parameter> getParameters() {
        return parameters;
    }

    public Keywords getKeywords() {
        return keywords;
    }

    public PageNumber getPageNumber() {
        return pageNumber;
    }

    public PageSize getPageSize() {
        return pageSize;
    }

    public RequireAllWords getRequireAllWords() {
        return requireAllWords;
    }

    public static class RequestParametersBuilder {
        private final List<Parameter> parameters = new ArrayList<>();

        private Keywords keywords = null;
        private PageNumber pageNumber = null;
        private PageSize pageSize = null;
        private RequireAllWords requireAllWords = null;

        private RequestParametersBuilder() {
        }

        public RequestParametersBuilder setKeywords(List<String> keywords) {
            Keywords parameter = Keywords.from(keywords);
            this.keywords = parameter;
            handleParameter(parameter);
            return this;
        }

        public RequestParametersBuilder setPageNumber(int pageNumber) {
            PageNumber parameter = PageNumber.from(pageNumber);
            this.pageNumber = parameter;
            handleParameter(parameter);
            return this;
        }

        public RequestParametersBuilder setPageSize(int pageSize) {
            PageSize parameter = PageSize.from(pageSize);
            this.pageSize = parameter;
            handleParameter(parameter);
            return this;
        }

        public RequestParametersBuilder setRequireAllWords(boolean requireAllWords) {
            RequireAllWords parameter = RequireAllWords.from(requireAllWords);
            this.requireAllWords = RequireAllWords.from(requireAllWords);
            handleParameter(parameter);
            return this;
        }

        private void handleParameter(Parameter parameter) {
            if (parameter != null) {
                parameters.add(parameter);
            }
        }

        public RequestParameters build() {
            return new RequestParameters(this);
        }
    }
}

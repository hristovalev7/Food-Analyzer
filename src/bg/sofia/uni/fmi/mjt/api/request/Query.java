package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.parameter.ApiKey;
import bg.sofia.uni.fmi.mjt.api.parameter.Parameter;

import java.util.List;

public class Query {
    private static final Character PARAMETER_SEPARATOR = '&';

    private Query() {
    }

    public static String from(ApiKey apiKey, List<Parameter> parameters) {
        return buildQuery(apiKey, parameters);
    }

    private static String buildQuery(ApiKey apiKey, List<Parameter> parameters) {
        StringBuilder queryBuilder = new StringBuilder();
        appendParameters(apiKey, parameters, queryBuilder);
        return queryBuilder.toString();
    }

    private static void appendParameters(ApiKey apiKey, List<Parameter> parameters, StringBuilder queryBuilder) {
        for (Parameter parameter : parameters) {
            queryBuilder.append(parameter.urlParameter());
            queryBuilder.append(PARAMETER_SEPARATOR);
        }
        queryBuilder.append(apiKey.urlParameter());
    }
}

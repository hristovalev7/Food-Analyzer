package bg.sofia.uni.fmi.mjt.api.request;

import bg.sofia.uni.fmi.mjt.api.parameter.Keywords;
import bg.sofia.uni.fmi.mjt.api.parameter.PageNumber;
import bg.sofia.uni.fmi.mjt.api.parameter.PageSize;
import bg.sofia.uni.fmi.mjt.api.parameter.Parameter;
import bg.sofia.uni.fmi.mjt.api.parameter.RequireAllWords;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import bg.sofia.uni.fmi.mjt.api.request.RequestParameters.RequestParametersBuilder;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class RequestParametersTest {
    private static final List<String> KEYWORDS_LIST = List.of("pancake", "coca-cola");
    private static final int PAGE_NUMBER = 1;
    private static final int PAGE_SIZE = 50;
    private static final boolean REQUIRE_ALL_WORDS = true;

    private RequestParametersBuilder requestParametersBuilder;

    @BeforeEach
    void setUp() {
        requestParametersBuilder = RequestParameters.builder();
    }

    @Test
    void testWhenSetKeywordsCalledThenKeywordsParameterIsSet() {
        Parameter expectedKeywords = Keywords.from(KEYWORDS_LIST);
        requestParametersBuilder.setKeywords(KEYWORDS_LIST);
        RequestParameters requestParameters = requestParametersBuilder.build();
        Parameter actualKeywords = requestParameters.getKeywords();
        assertEquals(expectedKeywords, actualKeywords,
            "The keywords parameter needs to be set after calling setKeywords()");
    }

    @Test
    void testWhenSetPageNumberCalledThenPageNumberParameterIsSet() {
        Parameter expectedPageNumber = PageNumber.from(PAGE_NUMBER);
        requestParametersBuilder.setPageNumber(PAGE_NUMBER);
        RequestParameters requestParameters = requestParametersBuilder.build();
        Parameter actualPageNumber = requestParameters.getPageNumber();
        assertEquals(expectedPageNumber, actualPageNumber,
            "The page number parameter needs to be set after calling setPageNumber()");
    }

    @Test
    void testWhenSetPageSizeCalledThenPageSizeParameterIsSet() {
        Parameter expectedPageSize = PageSize.from(PAGE_SIZE);
        requestParametersBuilder.setPageSize(PAGE_SIZE);
        RequestParameters requestParameters = requestParametersBuilder.build();
        Parameter actualPageSize = requestParameters.getPageSize();
        assertEquals(expectedPageSize, actualPageSize,
            "The page size parameter needs to be set after calling setPageSize()");
    }

    @Test
    void testWhenSetRequireAllWordsCalledThenRequireAllWordsIsSet() {
        Parameter expectedRequireAllWords = RequireAllWords.from(REQUIRE_ALL_WORDS);
        requestParametersBuilder.setRequireAllWords(REQUIRE_ALL_WORDS);
        RequestParameters requestParameters = requestParametersBuilder.build();
        Parameter actualRequireAllWords = requestParameters.getRequireAllWords();
        assertEquals(expectedRequireAllWords, actualRequireAllWords,
            "The require all words parameter needs to be set after calling setRequireAllWords()");
    }

    @Test
    void testWhenMultipleParametersSetThenTheseParametersAreSet() {
        Parameter expectedKeywords = Keywords.from(KEYWORDS_LIST);
        Parameter expectedPageNumber = PageNumber.from(PAGE_NUMBER);
        Parameter expectedPageSize = PageSize.from(PAGE_SIZE);
        Parameter expectedRequireAllWords = RequireAllWords.from(REQUIRE_ALL_WORDS);
        List<Parameter> expectedParametersSet =
            List.of(expectedKeywords, expectedPageNumber, expectedPageSize, expectedRequireAllWords);
        RequestParameters requestParameters = requestParametersBuilder
            .setKeywords(KEYWORDS_LIST)
            .setPageNumber(PAGE_NUMBER)
            .setPageSize(PAGE_SIZE)
            .setRequireAllWords(REQUIRE_ALL_WORDS)
            .build();
        List<Parameter> actualParametersSet = requestParameters.getParameters();
        assertEquals(expectedParametersSet, actualParametersSet);
    }
}

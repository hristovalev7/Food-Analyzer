package bg.sofia.uni.fmi.mjt.api.response;

import java.util.List;

public record APIResponse(int currentPage, int totalPages, List<Food> foods) {
}
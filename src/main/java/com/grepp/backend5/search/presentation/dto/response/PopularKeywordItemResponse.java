package com.grepp.backend5.search.presentation.dto.response;

public record PopularKeywordItemResponse (
        String keyword,
        long count
) {
}

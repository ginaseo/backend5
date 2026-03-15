package com.grepp.backend5.search.presentation.dto.response;

import java.util.List;

public record PopularKeywordResponse (
        List<PopularKeywordItemResponse> items
) {
}

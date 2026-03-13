package com.grepp.backend5.search.presentation.dto.response;

import java.util.List;

public record ProductSuggestResponse(
        List<ProductSuggestItemResponse> items
) {
}
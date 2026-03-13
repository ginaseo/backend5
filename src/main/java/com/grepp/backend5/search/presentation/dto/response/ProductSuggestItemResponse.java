package com.grepp.backend5.search.presentation.dto.response;

public record ProductSuggestItemResponse(
        String id,
        String name,
        String brand
) {
}
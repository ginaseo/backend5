package com.grepp.backend5.search.presentation.dto.response;

public record ProductFilterBucketResponse(
        String key,
        long count
) {
}
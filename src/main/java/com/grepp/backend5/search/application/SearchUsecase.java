package com.grepp.backend5.search.application;

import com.grepp.backend5.search.infrastructure.dto.ProductDocument;
import com.grepp.backend5.search.presentation.dto.request.IndexConfigRequest;
import com.grepp.backend5.search.presentation.dto.response.*;
import com.grepp.backend5.search.presentation.dto.request.ProductIndexRequest;
import org.springframework.data.domain.Pageable;

public interface SearchUsecase {
    ProductDocument indexProduct(ProductIndexRequest request);
    IndexUpdateResponse applyProductIndexConfig(IndexConfigRequest request);
    IndexStatusResponse getProductIndexStatus();
    ProductSearchResponse searchProducts(String keyword, String category, Pageable pageable);
    ProductSuggestResponse suggestProducts(String keyword, int size);
    ProductFilterAggregationResponse aggregateProductFilters(String keyword);

}

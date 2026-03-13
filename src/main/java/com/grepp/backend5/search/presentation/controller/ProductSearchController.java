package com.grepp.backend5.search.presentation.controller;

import com.grepp.backend5.search.application.SearchService;
import com.grepp.backend5.search.infrastructure.dto.ProductDocument;
import com.grepp.backend5.search.presentation.dto.request.ProductIndexRequest;
import com.grepp.backend5.search.presentation.dto.response.ProductFilterAggregationResponse;
import com.grepp.backend5.search.presentation.dto.response.ProductSearchResponse;
import com.grepp.backend5.search.presentation.dto.response.ProductSuggestResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
@Tag(name = "Search", description = "상품 검색")
// 검색/색인 관련 API 엔드포인트를 노출하는 컨트롤러
@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class ProductSearchController {
    private final SearchService searchService;
    @Operation(
        summary = "상품 색인",
        description = "ES 상품 인덱스에 문서를 저장합니다. id와 시간은 서버에서 자동 생성됩니다."
    )
    @PostMapping("/products")
    public ResponseEntity<ProductDocument> indexProduct(
        @RequestBody
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
                description = "상품 색인 요청",
                required = true,
                content = @Content(examples = @ExampleObject(value = "{\n  \"name\": \"남자 셔츠\",\n  \"brand\": \"SHOP\",\n  \"category\": \"shirts\",\n  \"price\": 59000\n}"))
        ) ProductIndexRequest request
    ) {
        ProductDocument saved = searchService.indexProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @Operation(
            summary = "상품 검색",
            description = "키워드와 카테고리로 엘라스틱서치 상품 인덱스를 조회합니다."
    )
    @GetMapping("/products")
    public ProductSearchResponse searchProducts(
            @Parameter(description = "검색 키워드", example = "남자 신발")
            @RequestParam(required = false) String keyword,
            @Parameter(description = "카테고리 필터", example = "shoes")
            @RequestParam(required = false) String category,
            @ParameterObject
            @PageableDefault(size = 10) Pageable pageable
    ) {
        return searchService.searchProducts(keyword, category, pageable);
    }

    @Operation(
            summary = "상품 자동완성",
            description = "입력한 키워드 기준으로 상품명 자동완성 목록을 조회합니다."
    )
    @GetMapping("/products/suggest")
    public ProductSuggestResponse suggestResponse(
            @Parameter(description = "자동완성 키워드", example = "나이")
            @RequestParam String keyword,
            @Parameter(description = "최대 반환 개수", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return searchService.suggestProducts(keyword, size);
    }

    @Operation(
            summary = "상품 필터 집계",
            description = "검색 키워드를 기준으로 브랜드, 카테고리, 가격대별 개수를 반환합니다."
    )
    @GetMapping("/products/filters")
    public ProductFilterAggregationResponse aggregateProductFilters(
            @Parameter(description = "검색 키워드", example = "운동화")
            @RequestParam(required = false) String keyword
    ) {
        return searchService.aggregateProductFilters(keyword);
    }
}

package com.grepp.backend5.search.application;

import com.grepp.backend5.search.presentation.dto.response.PopularKeywordResponse;

public interface SearchKeywordUsecase {
    void recordKeyword(String keyword);
    PopularKeywordResponse getPopularKeywords(int days, int size);
}

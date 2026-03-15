package com.grepp.backend5.search.infrastructure;

import com.grepp.backend5.search.infrastructure.dto.SearchKeywordDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface SearchKeywordRepository
        extends ElasticsearchRepository<SearchKeywordDocument, String> {
}

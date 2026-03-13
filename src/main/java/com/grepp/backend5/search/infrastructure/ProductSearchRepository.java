package com.grepp.backend5.search.infrastructure;

import com.grepp.backend5.search.infrastructure.dto.ProductDocument;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface ProductSearchRepository
        extends ElasticsearchRepository<ProductDocument, String> {
    ProductDocument save(ProductDocument doc);
}

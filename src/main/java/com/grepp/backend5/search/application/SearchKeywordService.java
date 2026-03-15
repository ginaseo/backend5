package com.grepp.backend5.search.application;

import co.elastic.clients.elasticsearch._types.aggregations.Aggregate;
import co.elastic.clients.elasticsearch._types.aggregations.Aggregation;
import co.elastic.clients.json.JsonData;
import com.grepp.backend5.search.infrastructure.SearchKeywordRepository;
import com.grepp.backend5.search.infrastructure.dto.SearchKeywordDocument;
import com.grepp.backend5.search.presentation.dto.response.PopularKeywordItemResponse;
import com.grepp.backend5.search.presentation.dto.response.PopularKeywordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.elasticsearch.client.elc.ElasticsearchAggregations;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SearchKeywordService implements SearchKeywordUsecase {

    private final SearchKeywordRepository repository;
    private final ElasticsearchOperations operations;

    @Override
    public void recordKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return;
        }

        String trimmed = keyword.trim();

        SearchKeywordDocument document = new SearchKeywordDocument(
                null,
                trimmed,
                trimmed.toLowerCase(),
                Instant.now()
        );

        repository.save(document);
    }

    @Override
    public PopularKeywordResponse getPopularKeywords(int days, int size) {
        Instant fromDate = Instant.now().minus(days, ChronoUnit.DAYS);
        String fromIso = fromDate.toString();

        NativeQuery query = NativeQuery.builder()
                .withQuery(q -> q.range(r -> r
                                .date(d -> d
                                        .field("searchedAt")
                                        .format("strict_date_optional_time")
                                        .gte((fromIso)))))
                .withMaxResults(0)
                .withAggregation("popularKeywords", Aggregation.of(a -> a
                        .terms(t -> t
                                .field("normalizedKeyword")
                                .size(size))))
                .build();

        SearchHits<SearchKeywordDocument> hits = operations.search(query, SearchKeywordDocument.class);
        ElasticsearchAggregations aggregations = (ElasticsearchAggregations) hits.getAggregations();

        if (aggregations == null || aggregations.get("popularKeywords") == null) {
            return new PopularKeywordResponse(List.of());
        }

        Aggregate popularKeywordsAgg = aggregations.get("popularKeywords").aggregation().getAggregate();
        List<PopularKeywordItemResponse> items = popularKeywordsAgg.sterms().buckets().array().stream()
                .map(bucket -> new PopularKeywordItemResponse(
                        bucket.key().stringValue(),
                        bucket.docCount()
                ))
                .toList();

        return new PopularKeywordResponse(items);
    }
}

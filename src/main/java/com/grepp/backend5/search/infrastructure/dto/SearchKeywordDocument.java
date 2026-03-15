package com.grepp.backend5.search.infrastructure.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.DateFormat;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

import java.time.Instant;

@Document(indexName = "search-keywords")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SearchKeywordDocument {

        @Id
        private String id;

        @Field(type = FieldType.Keyword)
        private String keyword;

        @Field(type = FieldType.Keyword)
        private String normalizedKeyword;

        @Field(type = FieldType.Date, format = DateFormat.date_time)
        private Instant searchedAt;

}

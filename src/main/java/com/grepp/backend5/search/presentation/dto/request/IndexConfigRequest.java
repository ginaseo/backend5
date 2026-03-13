package com.grepp.backend5.search.presentation.dto.request;

public record IndexConfigRequest(Integer numberOfShards,
                                 Integer numberOfReplicas) {
}

package io.testomat.junit5.api;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record TestData(
        String title,
        String status,
        @JsonProperty("test_id") String testId,
        @JsonProperty("suite_title") String suiteTitle,
        String file,
        @JsonProperty("run_time") Double runTime,
        String message,
        String stack
) {}

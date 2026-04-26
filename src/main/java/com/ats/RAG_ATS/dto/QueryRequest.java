package com.ats.RAG_ATS.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record QueryRequest(
        String userQuery,
        @Schema(example = "Country")
        String country,
        @Schema(example = "Junior")
        String seniorityLevel
) {
}

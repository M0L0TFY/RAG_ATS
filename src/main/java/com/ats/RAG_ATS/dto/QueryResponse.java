package com.ats.RAG_ATS.dto;

import java.util.Set;

public record QueryResponse(
        String answer,
        Set<String> sources
) {
}

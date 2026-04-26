package com.ats.RAG_ATS.service;

import com.ats.RAG_ATS.dto.QueryRequest;
import com.ats.RAG_ATS.dto.QueryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.VectorStoreRetriever;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ResumeService {
    private final VectorStore vectorStore;
    private final VectorStoreRetriever retriever;
    private final ChatModel chatModel;

    @Async
    @Transactional
    public void importResume(Resource pdfResource, String country, String seniorityLevel){
        // Extract the pdfResource document
        PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource);
        List<Document> documents = reader.get();

        // Clean the document of null bytes
        List<Document> cleanDocuments = documents.stream()
                .map(doc -> {
                    String cleanText = Objects.requireNonNull(doc.getText()).replace("\u0000", "");
                    return new Document(cleanText, doc.getMetadata());
                }).toList();

        // Transform and split the documents text into chunks
        List<Document> chunks = textSplitter(cleanDocuments);
        // Enrich the chunk with metadata for more context
        KeywordMetadataEnricher keywordEnricher = new KeywordMetadataEnricher(chatModel, 3);
        List<Document> enrichedChunks = keywordEnricher.apply(chunks);
        for (Document chunk : enrichedChunks) {
            chunk.getMetadata().put("country", country);
            chunk.getMetadata().put("seniority_level", seniorityLevel);
            chunk.getMetadata().put("file_name", Objects.requireNonNull(pdfResource.getFilename()));
        }

        // Load the embedded chunks into vector database
        vectorStore.accept(enrichedChunks);
    }

    public QueryResponse RAG(QueryRequest request){
        // Prepare metadata filters
        FilterExpressionBuilder filterBuilder = new FilterExpressionBuilder();
        var filterExpression = filterBuilder.and(
                filterBuilder.eq("country", request.country()),
                filterBuilder.gte("seniority_level", request.seniorityLevel())
        ).build();

        // Retrieve top 3 similar documents
        List<Document> similarDocuments = retriever.similaritySearch(
                SearchRequest.builder()
                        .query(request.userQuery())
                        .topK(3) // Return top 3 similar documents
                        .filterExpression(filterExpression)
                        .build());
        // Retrieve source files name from document metadata
        Set<String> sourceFiles = similarDocuments.stream()
                .map(doc ->
                    (String) doc.getMetadata().getOrDefault("file_name", "Unknown File")
                ).collect(Collectors.toSet());

        // Augment and build the prompt context based on similar documents
        String context = similarDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n-----\n"));

        // Prepare prompt
        String prompt = """
                You are an Application Tracking System evaluating top candidates for a certain job role.
                Using ONLY the given resume context, retrieve the most suitable candidate for the job.
                DO NOT MAKE UP NAMES OR EXPERIENCE and keep the answer short.
                
                CONTEXT:
                %s
                
                USER QUERY:
                %S
                """.formatted(context, request.userQuery());

        // Generate the output of the LLM model
        String answer = chatModel.call(prompt);

        return new QueryResponse(answer, sourceFiles);
    }


    private List<Document> textSplitter(List<Document> documents){
        // Build the transformer (TextSplitter) to split text into chunks
        TokenTextSplitter splitter = TokenTextSplitter.builder().build();
        return splitter.apply(documents);
    }
}

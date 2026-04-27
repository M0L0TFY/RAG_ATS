package com.ats.RAG_ATS.controller;

import com.ats.RAG_ATS.dto.QueryRequest;
import com.ats.RAG_ATS.dto.QueryResponse;
import com.ats.RAG_ATS.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/resumes")
@Tag(name = "Resume Service")
public class ResumeController {
    private final ResumeService resumeService;

    @Operation(summary = "Upload Resumes",
            description = "Allows the user to import multiple PDF resumes and keyword metadata.")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadResumes(
            @RequestPart("file") MultipartFile[] files,
            @RequestParam("country") String country,
            @RequestParam("seniorityLevel") String seniorityLevel
    ) {
        for (MultipartFile file : files){
            resumeService.importResume(file.getResource(), country, seniorityLevel);
        }
        return ResponseEntity.ok("Resumes imported successfully.");
    }

    @Operation(summary = "Query", description = "Allows the user to send a query and apply filter keywords.")
    @GetMapping
    public ResponseEntity<QueryResponse> query(@ParameterObject QueryRequest request) {
        return ResponseEntity.ok(resumeService.RAG(request));
    }
}

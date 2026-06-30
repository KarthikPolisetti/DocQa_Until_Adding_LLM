package com.portfolio.docqa.controller;

import com.portfolio.docqa.service.SimilaritySearchService;
import com.portfolio.docqa.service.LlmService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
public class QueryController {

    @Autowired
    private SimilaritySearchService similaritySearchService;

    @Autowired
    private LlmService llmService;

    @PostMapping("/{documentId}/query")
    public Map<String, Object> queryDocument(@PathVariable Long documentId, @RequestBody Map<String, String> request) {
        String question = request.get("question");

        // 1. Retrieve the top 5 most relevant chunks (The 'R' in RAG)
        List<String> relevantChunks = similaritySearchService.findSimilarityChunks(documentId, question, 5);

        // 2. Generate the answer using the AI (The 'A' and 'G' in RAG)
        String aiAnswer = llmService.generateAnswer(question, relevantChunks);

        // 3. Build the response payload
        Map<String, Object> response = new HashMap<>();
        response.put("question", question);
        response.put("answer", aiAnswer);
        response.put("sourceChunks", relevantChunks); // Returning sources is NOT optional!
        response.put("documentId", documentId);

        return response;
    }
}
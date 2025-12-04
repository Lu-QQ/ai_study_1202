package com.msun.ai.controller;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author luqianqi
 * @title: VectorController
 * @projectName ai_study_1202
 * @description: TODO
 * @date 2025/12/416:03
 */
@RequestMapping("/vector")
@RestController
public class VectorController {
    private final VectorStore vectorStore;
    public VectorController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }
    @RequestMapping("/insert")
    public void insertDocument(String document) {
        vectorStore.add(
                List.of(new Document(document))
        );
    }
}

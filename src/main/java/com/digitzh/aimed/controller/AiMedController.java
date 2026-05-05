package com.digitzh.aimed.controller;

import com.digitzh.aimed.assistant.AiMedAgent;
import com.digitzh.aimed.bean.ChatForm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

@Tag(name = "AiMed")
@RestController
@RequestMapping("/aimed")
public class AiMedController {

    @Autowired
    private AiMedAgent aiMedAgent;

    @Autowired
    private com.digitzh.aimed.service.EcgService ecgService;

    @Operation(summary = "对话")
    @PostMapping(value = "/chat", consumes = "multipart/form-data", produces = "text/stream;charset=utf-8")
    public Flux<String> chat(
            @RequestPart("data") ChatForm chatForm,
            @RequestPart(value = "image", required = false) org.springframework.web.multipart.MultipartFile image) {
        String message = chatForm.getMessage();

        if (image != null && !image.isEmpty()) {
            String analysisResult = ecgService.analyze(image);
            message += analysisResult;
        }

        return aiMedAgent.chat(chatForm.getMemoryId(), message);
    }
}

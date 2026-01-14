package com.example.senoir_project_capYaDoo.service;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Service
public class VoiceService {

    private final WebClient webClient =
            WebClient.create("http://localhost:8000");

    public Map<String, Object> processVoice(MultipartFile file) {

        return webClient.post()
                .uri("/ai/voice-intent")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(BodyInserters.fromMultipartData(
                        "file", file.getResource()
                ))
                .retrieve()
                .bodyToMono(Map.class)
                .block();
    }
}

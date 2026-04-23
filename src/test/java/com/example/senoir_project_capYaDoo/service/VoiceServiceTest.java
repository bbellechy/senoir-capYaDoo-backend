package com.example.senoir_project_capYaDoo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VoiceServiceTest {

    private VoiceService voiceService;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private WebClient.RequestBodySpec requestBodySpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    @Mock
    private WebClient.Builder webClientBuilder;

    @BeforeEach
    void setUp() {
        when(webClientBuilder.baseUrl(anyString())).thenReturn(webClientBuilder);
        when(webClientBuilder.build()).thenReturn(webClient);
        voiceService = new VoiceService(webClientBuilder);
    }

    @Test
    void testProcessVoice_Success() {
        // Given
        MultipartFile file = mock(MultipartFile.class);
        org.springframework.core.io.Resource resource = mock(org.springframework.core.io.Resource.class);
        when(file.getResource()).thenReturn(resource);
        
        Map<String, Object> mockResponse = Map.of("intent", "ADD_MEDICATION");

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.body(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.just(mockResponse));

        // When
        Map<String, Object> result = voiceService.processVoice(file);

        // Then
        assertNotNull(result);
        assertEquals("ADD_MEDICATION", result.get("intent"));
    }

    @Test
    void testProcessVoice_EmptyResponse() {
        // Given
        MultipartFile file = mock(MultipartFile.class);
        org.springframework.core.io.Resource resource = mock(org.springframework.core.io.Resource.class);
        when(file.getResource()).thenReturn(resource);

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        when(requestBodySpec.contentType(any())).thenReturn(requestBodySpec);
        when(requestBodySpec.body(any())).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
        when(responseSpec.bodyToMono(Map.class)).thenReturn(Mono.empty());

        // When
        Map<String, Object> result = voiceService.processVoice(file);

        // Then
        assertNull(result);
    }
}


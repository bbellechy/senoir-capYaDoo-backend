package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.service.VoiceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import com.example.senoir_project_capYaDoo.config.TestSecurityConfig;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = VoiceController.class, excludeAutoConfiguration = {
        org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.servlet.SecurityFilterAutoConfiguration.class,
        org.springframework.boot.autoconfigure.security.oauth2.resource.servlet.OAuth2ResourceServerAutoConfiguration.class
})
@Import(TestSecurityConfig.class)
@AutoConfigureMockMvc(addFilters = false)
class VoiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VoiceService voiceService;

    private MockMultipartFile file;
    private Map<String, Object> response;

    @BeforeEach
    void setUp() {
        file = new MockMultipartFile(
                "file",
                "test-audio.wav",
                MediaType.MULTIPART_FORM_DATA_VALUE,
                "test audio content".getBytes()
        );

        response = new HashMap<>();
        response.put("intent", "add_medication");
        response.put("confidence", 0.95);
    }

    @Test
    void testVoiceCommand_Success() throws Exception {
        // Given
        when(voiceService.processVoice(any())).thenReturn(response);

        // When & Then
        mockMvc.perform(multipart("/api/voice/command")
                        .file(file))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.intent").value("add_medication"))
                .andExpect(jsonPath("$.confidence").value(0.95));

        verify(voiceService).processVoice(any());
    }
}


package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.dto.InteractionCheckResponse;
import com.example.senoir_project_capYaDoo.service.DrugInteractionService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DrugInteractionControllerTest {

    @Mock
    private DrugInteractionService interactionService;

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private DrugInteractionController drugInteractionController;

    private UUID userId;
    private UUID masterMedId;
    private InteractionCheckResponse mockResponse;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        masterMedId = UUID.randomUUID();
        mockResponse = new InteractionCheckResponse(true, "Interaction found", Collections.singletonList("Drug A"));
    }

    @Test
    void testCheckInteraction_Success() {
        when(request.getAttribute("userId")).thenReturn(userId);
        when(interactionService.checkInteraction(eq(userId), eq("Drug B"), eq(masterMedId)))
                .thenReturn(mockResponse);

        ResponseEntity<InteractionCheckResponse> response = drugInteractionController.checkInteraction(request, "Drug B", masterMedId);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertTrue(response.getBody().isHasInteraction());
        assertEquals("Interaction found", response.getBody().getMessage());
        
        verify(interactionService, times(1)).checkInteraction(userId, "Drug B", masterMedId);
    }
    
    @Test
    void testCheckInteraction_NoUserId() {
        when(request.getAttribute("userId")).thenReturn(null);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            drugInteractionController.checkInteraction(request, "Drug B", masterMedId);
        });

        assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        assertTrue(exception.getMessage().contains("JWT is missing or invalid"));
        verify(interactionService, never()).checkInteraction(any(), any(), any());
    }
}

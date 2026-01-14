package com.example.senoir_project_capYaDoo.controllers;

import com.example.senoir_project_capYaDoo.service.VoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/voice")
public class VoiceController {

    @Autowired
    private VoiceService voiceService;

    @PostMapping("/command")
    public ResponseEntity<?> voiceCommand(
            @RequestPart MultipartFile file
    ) {
        return ResponseEntity.ok(
                voiceService.processVoice(file)
        );
    }
}

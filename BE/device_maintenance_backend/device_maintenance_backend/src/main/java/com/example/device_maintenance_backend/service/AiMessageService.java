package com.example.device_maintenance_backend.service;

import com.example.device_maintenance_backend.dto.request.SendAiMessageRequestDTO;
import com.example.device_maintenance_backend.dto.response.SendAiMessageResponseDTO;
import com.example.device_maintenance_backend.security.MaintenanceActor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AiMessageService {
    private static final Logger log = LoggerFactory.getLogger(AiMessageService.class);
    private final AiMessageStore store;
    private final GeminiClient gemini;

    public AiMessageService(AiMessageStore store, GeminiClient gemini) {
        this.store = store;
        this.gemini = gemini;
    }

    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    public SendAiMessageResponseDTO send(long sessionId, SendAiMessageRequestDTO request, MaintenanceActor actor) {
        String message = request.message();
        if (message == null || message.isBlank() || message.length() > 4000) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a message of 1 to 4000 characters");
        }
        var turn = store.prepare(sessionId, message.strip(), actor);
        try {
            // The reusable client receives no actor, JWT or internal reservation token.
            var reply = turn.rememberedName()==null ? gemini.reply(turn.equipment(), turn.history(), turn.message())
                    : gemini.replyWithMemory(turn.equipment(),turn.history(),turn.message(),null,turn.rememberedName());
            return store.complete(turn, reply);
        } finally {
            try {
                store.release(turn);
            } catch (RuntimeException exception) {
                // The expiring lease recovers after process/DB failures; do not expose exception contents.
                log.warn("Could not release message reservation for AI session {}", sessionId);
            }
        }
    }
}

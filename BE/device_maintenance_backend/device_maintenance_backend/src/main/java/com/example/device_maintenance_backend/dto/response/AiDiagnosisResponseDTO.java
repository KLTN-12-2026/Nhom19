package com.example.device_maintenance_backend.dto.response;
public record AiDiagnosisResponseDTO(Long sessionId,boolean ready,String title,String description,String guidance,String question) { }

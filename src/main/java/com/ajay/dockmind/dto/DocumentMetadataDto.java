package com.ajay.dockmind.dto;

import com.ajay.dockmind.entity.DocumentStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public class DocumentMetadataDto {
    private UUID id;
    private  String filename;
    private  String contentType;
    private  Long fileSize;
    private Integer totalPages;
    private  Integer totalChunks;
    private DocumentStatus status;
    private  String errorMessage;
    private LocalDateTime createdAt;
    private  LocalDateTime updatedAt;
}

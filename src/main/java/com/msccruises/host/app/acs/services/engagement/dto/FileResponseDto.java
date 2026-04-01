package com.msccruises.host.app.acs.services.engagement.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FileResponseDto {
    private String extension;
    private byte[] base64;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private Date utcUpdate;
    private UUID uiFile;
    private String contentType;
}
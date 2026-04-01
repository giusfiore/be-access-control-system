package com.msccruises.host.app.acs.config.client.pelago.accounting.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.format.annotation.DateTimeFormat.ISO;

import java.util.Date;
import java.util.UUID;

@Data
public class FssResponseItemDto {

	private String extension;
	private byte[] base64;
	@DateTimeFormat(iso = ISO.DATE_TIME)
	private Date utcUpdate;
	private UUID uiFile;
	private String contentType;
}

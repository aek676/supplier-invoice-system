package com.anass.supplierinvoiceapi.dto;

import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ErrorResponseDTO {

  private LocalDateTime timestamp;
  private int status;
  private String message;

  public ErrorResponseDTO(int status, String message) {
    this.timestamp = LocalDateTime.now();
    this.status = status;
    this.message = message;
  }
}

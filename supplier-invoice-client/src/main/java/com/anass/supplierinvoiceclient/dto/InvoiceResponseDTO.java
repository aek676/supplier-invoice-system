package com.anass.supplierinvoiceclient.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InvoiceResponseDTO {

  private String invoiceNumber;
  private LocalDate date;
  private BigDecimal amount;
}

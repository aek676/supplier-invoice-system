package com.anass.supplierinvoiceclient.dto;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class InvoiceListResponseDTO {

  private List<InvoiceResponseDTO> invoices;
}

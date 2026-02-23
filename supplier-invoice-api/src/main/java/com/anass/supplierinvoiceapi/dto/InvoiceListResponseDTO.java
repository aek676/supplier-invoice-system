package com.anass.supplierinvoiceapi.dto;

import java.util.List;

import org.springframework.hateoas.RepresentationModel;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceListResponseDTO extends RepresentationModel<InvoiceListResponseDTO> {

  private List<InvoiceResponseDTO> invoices;
}

package com.anass.supplierinvoiceapi.dto;

import org.springframework.hateoas.RepresentationModel;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SupplierResponseDTO extends RepresentationModel<SupplierResponseDTO> {

  private String cif;
  private String name;
  private String email;
  private String internalCode;
}

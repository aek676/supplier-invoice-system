package com.anass.supplierinvoiceclient.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class SupplierResponseDTO {

  private String cif;
  private String name;
  private String email;
  private String internalCode;
}

package com.anass.supplierinvoiceapi.domain.exception;

public class SupplierNotFoundException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  public SupplierNotFoundException(String cif) {
    super("Supplier not found with CIF: " + cif);
  }
}

package com.anass.supplierinvoiceapi.service;

import org.springframework.stereotype.Service;

import com.anass.supplierinvoiceapi.domain.entity.Supplier;
import com.anass.supplierinvoiceapi.domain.exception.SupplierNotFoundException;
import com.anass.supplierinvoiceapi.repository.SupplierRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupplierService {

  private final SupplierRepository supplierRepository;

  public Supplier findByCif(String cif) {
    return supplierRepository.findByCif(cif)
        .orElseThrow(() -> new SupplierNotFoundException(cif));
  }
}

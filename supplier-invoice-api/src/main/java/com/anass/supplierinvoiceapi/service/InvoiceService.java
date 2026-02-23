package com.anass.supplierinvoiceapi.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

import com.anass.supplierinvoiceapi.domain.entity.Invoice;
import com.anass.supplierinvoiceapi.domain.exception.SupplierNotFoundException;
import com.anass.supplierinvoiceapi.repository.InvoiceRepository;
import com.anass.supplierinvoiceapi.repository.SupplierRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InvoiceService {

  private final InvoiceRepository invoiceRepository;
  private final SupplierRepository supplierRepository;

  public List<Invoice> findInvoicesByCifAndDateRange(String cif, LocalDate startDate, LocalDate endDate) {
    supplierRepository.findByCif(cif)
        .orElseThrow(() -> new SupplierNotFoundException(cif));

    if (startDate.isAfter(endDate)) {
      throw new IllegalArgumentException("Start date cannot be after end date");
    }

    return invoiceRepository.findBySupplierCifAndDateBetween(cif, startDate, endDate);
  }
}

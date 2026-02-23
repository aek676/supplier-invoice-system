package com.anass.supplierinvoiceapi.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.anass.supplierinvoiceapi.controller.assembler.InvoiceModelAssembler;
import com.anass.supplierinvoiceapi.controller.assembler.SupplierModelAssembler;
import com.anass.supplierinvoiceapi.domain.entity.Invoice;
import com.anass.supplierinvoiceapi.domain.entity.Supplier;
import com.anass.supplierinvoiceapi.dto.InvoiceListResponseDTO;
import com.anass.supplierinvoiceapi.dto.SupplierResponseDTO;
import com.anass.supplierinvoiceapi.service.InvoiceService;
import com.anass.supplierinvoiceapi.service.SupplierService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("suppliers/")
@RequiredArgsConstructor
public class SupplierController {

  private final SupplierService supplierService;
  private final InvoiceService invoiceService;
  private final SupplierModelAssembler supplierModelAssembler;
  private final InvoiceModelAssembler invoiceModelAssembler;

  @GetMapping("{cif}")
  public ResponseEntity<SupplierResponseDTO> getSupplier(@PathVariable String cif) {
    Supplier supplier = supplierService.findByCif(cif);
    SupplierResponseDTO dto = supplierModelAssembler.toModel(supplier);
    return ResponseEntity.ok(dto);
  }

  @GetMapping("{cif}/invoices")
  public ResponseEntity<InvoiceListResponseDTO> getInvoices(
      @PathVariable String cif,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
    List<Invoice> invoices = invoiceService.findInvoicesByCifAndDateRange(cif, startDate, endDate);
    InvoiceListResponseDTO dto = invoiceModelAssembler.toModel(invoices, cif, startDate, endDate);
    return ResponseEntity.ok(dto);
  }
}

package com.anass.supplierinvoiceclient.client;

import java.time.LocalDate;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.anass.supplierinvoiceclient.dto.InvoiceListResponseDTO;
import com.anass.supplierinvoiceclient.dto.SupplierResponseDTO;

@FeignClient(name = "supplier-api", url = "${supplier.api.url}")
public interface SupplierClient {

  @GetMapping("/suppliers/{cif}")
  SupplierResponseDTO getSupplier(@PathVariable String cif);

  @GetMapping("/suppliers/{cif}/invoices")
  InvoiceListResponseDTO getInvoices(
      @PathVariable String cif,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate);
}

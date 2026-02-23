package com.anass.supplierinvoiceapi.controller.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.anass.supplierinvoiceapi.controller.SupplierController;
import com.anass.supplierinvoiceapi.domain.entity.Invoice;
import com.anass.supplierinvoiceapi.dto.InvoiceListResponseDTO;
import com.anass.supplierinvoiceapi.dto.InvoiceResponseDTO;

@Component
public class InvoiceModelAssembler {

  public InvoiceListResponseDTO toModel(List<Invoice> invoices, String cif, LocalDate startDate, LocalDate endDate) {
    List<InvoiceResponseDTO> invoiceDTOs = invoices.stream()
        .map(this::toDTO)
        .collect(Collectors.toList());

    InvoiceListResponseDTO dto = new InvoiceListResponseDTO(invoiceDTOs);

    dto.add(linkTo(methodOn(SupplierController.class).getInvoices(cif, startDate, endDate)).withSelfRel());
    dto.add(linkTo(methodOn(SupplierController.class).getSupplier(cif)).withRel("supplier"));

    return dto;
  }

  private InvoiceResponseDTO toDTO(Invoice invoice) {
    InvoiceResponseDTO dto = new InvoiceResponseDTO();
    dto.setInvoiceNumber(invoice.getInvoiceNumber());
    dto.setDate(invoice.getDate());
    dto.setAmount(invoice.getAmount());
    return dto;
  }
}

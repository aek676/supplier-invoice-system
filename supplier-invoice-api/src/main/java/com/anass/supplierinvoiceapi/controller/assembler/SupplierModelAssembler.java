package com.anass.supplierinvoiceapi.controller.assembler;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import com.anass.supplierinvoiceapi.controller.SupplierController;
import com.anass.supplierinvoiceapi.domain.entity.Supplier;
import com.anass.supplierinvoiceapi.dto.SupplierResponseDTO;

@Component
public class SupplierModelAssembler implements RepresentationModelAssembler<Supplier, SupplierResponseDTO> {

  @Override
  public SupplierResponseDTO toModel(Supplier supplier) {
    SupplierResponseDTO dto = new SupplierResponseDTO();
    dto.setCif(supplier.getCif());
    dto.setName(supplier.getName());
    dto.setEmail(supplier.getEmail());
    dto.setInternalCode(supplier.getInternalCode());

    dto.add(linkTo(methodOn(SupplierController.class).getSupplier(supplier.getCif())).withSelfRel());
    dto.add(linkTo(methodOn(SupplierController.class).getInvoices(supplier.getCif(), null, null)).withRel("invoices"));

    return dto;
  }
}

package com.anass.supplierinvoiceclient;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.anass.supplierinvoiceclient.client.SupplierClient;
import com.anass.supplierinvoiceclient.dto.InvoiceListResponseDTO;
import com.anass.supplierinvoiceclient.dto.InvoiceResponseDTO;
import com.anass.supplierinvoiceclient.dto.SupplierResponseDTO;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;

@ExtendWith(MockitoExtension.class)
@DisplayName("SupplierInvoiceClientApplication Tests")
class SupplierInvoiceClientApplicationTests {

  @Mock
  private SupplierClient supplierClient;

  @InjectMocks
  private SupplierInvoiceClientApplication application;

  @Test
  @DisplayName("CommandLineRunner executes successfully when API responds correctly")
  void commandLineRunner_executesSuccessfully() throws Exception {
    SupplierResponseDTO supplierDTO = new SupplierResponseDTO();
    supplierDTO.setCif("A12345678");
    supplierDTO.setName("Acme Corp");
    supplierDTO.setEmail("contact@acme.com");
    supplierDTO.setInternalCode("SUP-001");

    InvoiceResponseDTO invoiceDTO = new InvoiceResponseDTO();
    invoiceDTO.setInvoiceNumber("INV-2024-001");
    invoiceDTO.setDate(LocalDate.of(2024, 1, 15));
    invoiceDTO.setAmount(new BigDecimal("1500.00"));

    InvoiceListResponseDTO invoiceListDTO = new InvoiceListResponseDTO();
    invoiceListDTO.setInvoices(Arrays.asList(invoiceDTO));

    when(supplierClient.getSupplier("A12345678")).thenReturn(supplierDTO);
    when(supplierClient.getInvoices(eq("A12345678"), any(LocalDate.class), any(LocalDate.class)))
        .thenReturn(invoiceListDTO);

    assertThatCode(() -> application.test(supplierClient).run())
        .doesNotThrowAnyException();
  }

  @Test
  @DisplayName("CommandLineRunner throws exception when API returns error")
  void commandLineRunner_throwsException_whenApiFails() throws Exception {
    Request request = Request.create(
        Request.HttpMethod.GET, "/suppliers/A12345678",
        Collections.emptyMap(), null, new RequestTemplate());
    when(supplierClient.getSupplier("A12345678"))
        .thenThrow(new FeignException.NotFound(
            "Supplier not found", request, null, Collections.emptyMap()));

    assertThatThrownBy(() -> application.test(supplierClient).run())
        .isInstanceOf(FeignException.NotFound.class);
  }
}

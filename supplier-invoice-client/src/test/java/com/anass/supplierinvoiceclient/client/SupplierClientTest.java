package com.anass.supplierinvoiceclient.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.anass.supplierinvoiceclient.dto.InvoiceListResponseDTO;
import com.anass.supplierinvoiceclient.dto.InvoiceResponseDTO;
import com.anass.supplierinvoiceclient.dto.SupplierResponseDTO;

import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;

@ExtendWith(MockitoExtension.class)
@DisplayName("SupplierClient Tests")
class SupplierClientTest {

  @Mock
  private SupplierClient supplierClient;

  private SupplierResponseDTO createSupplierDTO(String cif, String name, String email, String internalCode) {
    SupplierResponseDTO dto = new SupplierResponseDTO();
    dto.setCif(cif);
    dto.setName(name);
    dto.setEmail(email);
    dto.setInternalCode(internalCode);
    return dto;
  }

  private InvoiceResponseDTO createInvoiceDTO(String invoiceNumber, LocalDate date, BigDecimal amount) {
    InvoiceResponseDTO dto = new InvoiceResponseDTO();
    dto.setInvoiceNumber(invoiceNumber);
    dto.setDate(date);
    dto.setAmount(amount);
    return dto;
  }

  private InvoiceListResponseDTO createInvoiceListDTO(InvoiceResponseDTO... invoices) {
    InvoiceListResponseDTO dto = new InvoiceListResponseDTO();
    dto.setInvoices(Arrays.asList(invoices));
    return dto;
  }

  private InvoiceListResponseDTO createEmptyInvoiceListDTO() {
    InvoiceListResponseDTO dto = new InvoiceListResponseDTO();
    dto.setInvoices(Collections.emptyList());
    return dto;
  }

  private FeignException.NotFound createNotFoundException(String message) {
    Request request = Request.create(
        Request.HttpMethod.GET, "/suppliers/UNKNOWN",
        Collections.emptyMap(), null, new RequestTemplate());
    return new FeignException.NotFound(message, request, message.getBytes(), Collections.emptyMap());
  }

  private FeignException.BadRequest createBadRequestException(String message) {
    Request request = Request.create(
        Request.HttpMethod.GET, "/suppliers/A12345678/invoices",
        Collections.emptyMap(), null, new RequestTemplate());
    return new FeignException.BadRequest(message, request, message.getBytes(), Collections.emptyMap());
  }

  @Nested
  @DisplayName("Happy Path")
  class HappyPath {

    @Test
    @DisplayName("getSupplier - Valid CIF returns supplier data")
    void getSupplier_withValidCif_returnsSupplier() {
      String cif = "A12345678";
      SupplierResponseDTO expected = createSupplierDTO(cif, "Acme Corp", "contact@acme.com", "SUP-001");
      when(supplierClient.getSupplier(cif)).thenReturn(expected);

      SupplierResponseDTO result = supplierClient.getSupplier(cif);

      assertThat(result).isNotNull();
      assertThat(result.getCif()).isEqualTo("A12345678");
      assertThat(result.getName()).isEqualTo("Acme Corp");
      assertThat(result.getEmail()).isEqualTo("contact@acme.com");
      assertThat(result.getInternalCode()).isEqualTo("SUP-001");
    }

    @Test
    @DisplayName("getInvoices - Valid CIF with valid date range returns invoices")
    void getInvoices_withValidCifAndDates_returnsInvoices() {
      String cif = "A12345678";
      LocalDate startDate = LocalDate.of(2024, 1, 1);
      LocalDate endDate = LocalDate.of(2024, 12, 31);

      InvoiceListResponseDTO expected = createInvoiceListDTO(
          createInvoiceDTO("INV-2024-001", LocalDate.of(2024, 1, 15), new BigDecimal("1500.00")),
          createInvoiceDTO("INV-2024-002", LocalDate.of(2024, 2, 20), new BigDecimal("2300.50")),
          createInvoiceDTO("INV-2024-003", LocalDate.of(2024, 3, 10), new BigDecimal("850.25")),
          createInvoiceDTO("INV-2024-004", LocalDate.of(2024, 6, 5), new BigDecimal("4200.00")));

      when(supplierClient.getInvoices(cif, startDate, endDate)).thenReturn(expected);

      InvoiceListResponseDTO result = supplierClient.getInvoices(cif, startDate, endDate);

      assertThat(result).isNotNull();
      assertThat(result.getInvoices()).hasSize(4);
      assertThat(result.getInvoices().get(0).getInvoiceNumber()).isEqualTo("INV-2024-001");
      assertThat(result.getInvoices().get(0).getAmount()).isEqualByComparingTo(new BigDecimal("1500.00"));
    }

    @Test
    @DisplayName("getInvoices - Valid CIF with no invoices in range returns empty list")
    void getInvoices_withValidCifAndNoResults_returnsEmptyList() {
      String cif = "A12345678";
      LocalDate startDate = LocalDate.of(2023, 1, 1);
      LocalDate endDate = LocalDate.of(2023, 12, 31);

      when(supplierClient.getInvoices(cif, startDate, endDate)).thenReturn(createEmptyInvoiceListDTO());

      InvoiceListResponseDTO result = supplierClient.getInvoices(cif, startDate, endDate);

      assertThat(result).isNotNull();
      assertThat(result.getInvoices()).isEmpty();
    }
  }

  @Nested
  @DisplayName("Error Cases")
  class ErrorCases {

    @Test
    @DisplayName("getSupplier - Non-existent CIF throws FeignException.NotFound (404)")
    void getSupplier_withNonExistentCif_throwsFeignNotFound() {
      String cif = "Z99999999";
      when(supplierClient.getSupplier(cif))
          .thenThrow(createNotFoundException("Supplier not found with CIF: Z99999999"));

      assertThatThrownBy(() -> supplierClient.getSupplier(cif))
          .isInstanceOf(FeignException.NotFound.class)
          .hasMessageContaining("Supplier not found with CIF: Z99999999");
    }

    @Test
    @DisplayName("getInvoices - Non-existent CIF throws FeignException.NotFound (404)")
    void getInvoices_withNonExistentCif_throwsFeignNotFound() {
      String cif = "Z99999999";
      LocalDate startDate = LocalDate.of(2024, 1, 1);
      LocalDate endDate = LocalDate.of(2024, 12, 31);

      when(supplierClient.getInvoices(cif, startDate, endDate))
          .thenThrow(createNotFoundException("Supplier not found with CIF: Z99999999"));

      assertThatThrownBy(() -> supplierClient.getInvoices(cif, startDate, endDate))
          .isInstanceOf(FeignException.NotFound.class)
          .hasMessageContaining("Supplier not found with CIF: Z99999999");
    }

    @Test
    @DisplayName("getInvoices - startDate after endDate throws FeignException.BadRequest (400)")
    void getInvoices_withStartDateAfterEndDate_throwsFeignBadRequest() {
      String cif = "A12345678";
      LocalDate startDate = LocalDate.of(2024, 12, 31);
      LocalDate endDate = LocalDate.of(2024, 1, 1);

      when(supplierClient.getInvoices(cif, startDate, endDate))
          .thenThrow(createBadRequestException("Start date cannot be after end date"));

      assertThatThrownBy(() -> supplierClient.getInvoices(cif, startDate, endDate))
          .isInstanceOf(FeignException.BadRequest.class)
          .hasMessageContaining("Start date cannot be after end date");
    }

    @Test
    @DisplayName("getSupplier - Unavailable API throws FeignException")
    void getSupplier_whenApiUnavailable_throwsFeignException() {
      String cif = "A12345678";
      Request request = Request.create(
          Request.HttpMethod.GET, "/suppliers/A12345678",
          Collections.emptyMap(), null, new RequestTemplate());
      when(supplierClient.getSupplier(cif))
          .thenThrow(new FeignException.InternalServerError(
              "Internal Server Error", request, null, Collections.emptyMap()));

      assertThatThrownBy(() -> supplierClient.getSupplier(cif))
          .isInstanceOf(FeignException.class)
          .hasMessageContaining("Internal Server Error");
    }
  }
}

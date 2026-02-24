package com.anass.supplierinvoiceclient;

import java.time.LocalDate;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import com.anass.supplierinvoiceclient.client.SupplierClient;
import com.anass.supplierinvoiceclient.dto.InvoiceListResponseDTO;
import com.anass.supplierinvoiceclient.dto.SupplierResponseDTO;

@SpringBootApplication
@EnableFeignClients
@Slf4j
public class SupplierInvoiceClientApplication {

  public static void main(String[] args) {
    SpringApplication.run(SupplierInvoiceClientApplication.class, args);
  }

  @Bean
  public CommandLineRunner test(SupplierClient supplierClient) {
    return args -> {
      log.info("=== Testing SupplierClient ===");

      SupplierResponseDTO supplier = supplierClient.getSupplier("A12345678");
      log.info("Supplier: {}", supplier.getName());
      log.info("Email: {}", supplier.getEmail());

      InvoiceListResponseDTO invoices = supplierClient.getInvoices(
          "A12345678",
          LocalDate.of(2024, 1, 1),
          LocalDate.of(2024, 12, 31));
      log.info("Invoices: {}", invoices.getInvoices().size());
    };
  }

}

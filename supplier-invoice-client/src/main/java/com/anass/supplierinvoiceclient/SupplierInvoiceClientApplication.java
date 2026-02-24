package com.anass.supplierinvoiceclient;

import java.time.LocalDate;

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
public class SupplierInvoiceClientApplication {

  public static void main(String[] args) {
    SpringApplication.run(SupplierInvoiceClientApplication.class, args);
  }

  @Bean
  public CommandLineRunner test(SupplierClient supplierClient) {
    return args -> {
      System.out.println("=== Probando SupplierClient ===");

      SupplierResponseDTO supplier = supplierClient.getSupplier("A12345678");
      System.out.println("Proveedor: " + supplier.getName());
      System.out.println("Email: " + supplier.getEmail());

      InvoiceListResponseDTO invoices = supplierClient.getInvoices(
          "A12345678",
          LocalDate.of(2024, 1, 1),
          LocalDate.of(2024, 12, 31));
      System.out.println("Facturas: " + invoices.getInvoices().size());
    };
  }

}

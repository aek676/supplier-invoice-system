package com.anass.supplierinvoiceapi.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.anass.supplierinvoiceapi.domain.entity.Supplier;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, Long> {

  Optional<Supplier> findByCif(String cif);
}

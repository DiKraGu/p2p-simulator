package com.sap.p2p_simulator.repository;

import com.sap.p2p_simulator.model.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
}

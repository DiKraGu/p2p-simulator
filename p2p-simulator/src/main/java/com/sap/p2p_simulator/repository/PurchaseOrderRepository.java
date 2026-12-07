package com.sap.p2p_simulator.repository;

import com.sap.p2p_simulator.model.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    // Permet de retrouver une commande directement par son numéro SAP (PO-XXXX)
    Optional<PurchaseOrder> findByPoNumber(String poNumber);
}
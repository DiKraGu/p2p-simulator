package com.sap.p2p_simulator.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Représente la Facture Fournisseur (Logistics Invoice Verification - LIV).
 * Valide le rapprochement 3-Way Match (PO vs Goods Receipt vs Facture).
 */
@Entity
@Table(name = "invoices")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String invoiceNumber;

    @OneToOne
    @JoinColumn(name = "po_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    private BigDecimal invoicedAmount;

    // Indique si le contrôle 3-Way Match est conforme (Montant Facturé == Montant Commande)
    private Boolean isMatched;

    private LocalDateTime invoiceDate;
}
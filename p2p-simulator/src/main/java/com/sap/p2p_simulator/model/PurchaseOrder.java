package com.sap.p2p_simulator.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Représente une Commande d'Achat (Purchase Order - PO) dans SAP MM.
 * Statuts possibles : CREATED -> RECEIVED (après Mouvement 101) -> INVOICED (après LIV).
 */
@Entity
@Table(name = "purchase_orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Numéro unique de commande SAP (ex: PO-8A3B12)
    @Column(unique = true, nullable = false)
    private String poNumber;

    // Identifiant du fournisseur (Vendor) et de l'article (Material)
    private String vendorId;
    private String materialId;

    private Integer orderedQuantity;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;

    // Statut du flux P2P
    @Enumerated(EnumType.STRING)
    private POStatus status;

    private LocalDateTime createdAt;

    public enum POStatus {
        CREATED,   // Commande créée
        RECEIVED,  // Marchandise reçue (Mouvement 101)
        INVOICED   // Facture contrôlée (3-Way Match validé)
    }
}
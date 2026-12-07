package com.sap.p2p_simulator.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Représente l'Entrée de Marchandise (Goods Receipt - GR).
 * Correspond au mouvement de stock 101 dans SAP MM.
 */
@Entity
@Table(name = "goods_receipts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GoodsReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Numéro de document matériel SAP (ex: GR-101-9F2D)
    @Column(unique = true, nullable = false)
    private String grNumber;

    // Type de mouvement SAP MM (101 = Entrée de marchandise pour commande)
    private String movementType;

    // Association 1-à-1 avec la commande d'achat d'origine
    @OneToOne
    @JoinColumn(name = "po_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    private Integer receivedQuantity;
    private String plantId; // Division / Entrepôt de réception
    private LocalDateTime postingDate;
}

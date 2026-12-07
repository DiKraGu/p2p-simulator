package com.sap.p2p_simulator.service;

import com.sap.p2p_simulator.model.*;
import com.sap.p2p_simulator.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Service métier central orchestrant le flux Procure-to-Pay (P2P).
 * Respecte les principes SAP Clean Core en découplant la logique d'affaires.
 */
@Service
public class P2PService {

    private final PurchaseOrderRepository poRepository;
    private final GoodsReceiptRepository grRepository;
    private final InvoiceRepository invoiceRepository;

    public P2PService(PurchaseOrderRepository poRepository,
                      GoodsReceiptRepository grRepository,
                      InvoiceRepository invoiceRepository) {
        this.poRepository = poRepository;
        this.grRepository = grRepository;
        this.invoiceRepository = invoiceRepository;
    }

    // ÉTAPE 1 : Création de la Commande d'Achat (PO)
    @Transactional
    public PurchaseOrder createPurchaseOrder(String vendorId, String materialId, Integer quantity, BigDecimal unitPrice) {
        BigDecimal total = unitPrice.multiply(BigDecimal.valueOf(quantity));

        PurchaseOrder po = PurchaseOrder.builder()
                .poNumber("PO-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .vendorId(vendorId)
                .materialId(materialId)
                .orderedQuantity(quantity)
                .unitPrice(unitPrice)
                .totalAmount(total)
                .status(PurchaseOrder.POStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .build();

        return poRepository.save(po);
    }

    // ÉTAPE 2 : Entrée de Marchandise (Mouvement 101 SAP MM)
    @Transactional
    public GoodsReceipt postGoodsReceipt(String poNumber, Integer receivedQuantity, String plantId) {
        PurchaseOrder po = poRepository.findByPoNumber(poNumber)
                .orElseThrow(() -> new RuntimeException("Commande d'achat non trouvée : " + poNumber));

        // Règle de gestion : Pas de double réception
        if (po.getStatus() != PurchaseOrder.POStatus.CREATED) {
            throw new IllegalStateException("L'entrée de marchandise a déjà été traitée pour cette commande.");
        }

        GoodsReceipt gr = GoodsReceipt.builder()
                .grNumber("GR-101-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .movementType("101") // Code Mouvement 101 SAP MM
                .purchaseOrder(po)
                .receivedQuantity(receivedQuantity)
                .plantId(plantId)
                .postingDate(LocalDateTime.now())
                .build();

        // Mise à jour du statut PO
        po.setStatus(PurchaseOrder.POStatus.RECEIVED);
        poRepository.save(po);

        return grRepository.save(gr);
    }

    // ÉTAPE 3 : Contrôle Facture LIV (Logistics Invoice Verification - 3-Way Match)
    @Transactional
    public Invoice processInvoice(String poNumber, BigDecimal invoicedAmount) {
        PurchaseOrder po = poRepository.findByPoNumber(poNumber)
                .orElseThrow(() -> new RuntimeException("Commande d'achat non trouvée : " + poNumber));

        // Règle de gestion : L'entrée de marchandise doit précéder la facture
        if (po.getStatus() != PurchaseOrder.POStatus.RECEIVED) {
            throw new IllegalStateException("Contrôle facture impossible : aucune entrée de marchandise (Mouvement 101) enregistrée.");
        }

        // Rapprochement 3-Way Match (Montant Commande == Montant Facturé)
        boolean matched = po.getTotalAmount().compareTo(invoicedAmount) == 0;

        Invoice invoice = Invoice.builder()
                .invoiceNumber("INV-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase())
                .purchaseOrder(po)
                .invoicedAmount(invoicedAmount)
                .isMatched(matched)
                .invoiceDate(LocalDateTime.now())
                .build();

        if (matched) {
            po.setStatus(PurchaseOrder.POStatus.INVOICED);
            poRepository.save(po);
        }

        return invoiceRepository.save(invoice);
    }

    public List<PurchaseOrder> getAllPurchaseOrders() {
        return poRepository.findAll();
    }
}
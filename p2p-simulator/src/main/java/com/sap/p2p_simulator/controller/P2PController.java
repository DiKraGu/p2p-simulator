package com.sap.p2p_simulator.controller;

import com.sap.p2p_simulator.model.*;
import com.sap.p2p_simulator.service.P2PService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Contrôleur REST exposant les endpoints Clean Core OpenAPI.
 */
@RestController
@RequestMapping("/api/v1/p2p")
@CrossOrigin(origins = "*")
@Tag(name = "Clean Core SAP MM P2P API", description = "Endpoints d'intégration du flux Procure-to-Pay SAP MM")
public class P2PController {

    private final P2PService p2pService;

    public P2PController(P2PService p2pService) {
        this.p2pService = p2pService;
    }

    @PostMapping("/purchase-orders")
    @Operation(summary = "Étape 1 : Créer une Commande d'Achat (PO)")
    public ResponseEntity<PurchaseOrder> createPO(@RequestParam String vendorId,
                                                  @RequestParam String materialId,
                                                  @RequestParam Integer quantity,
                                                  @RequestParam BigDecimal unitPrice) {
        return ResponseEntity.ok(p2pService.createPurchaseOrder(vendorId, materialId, quantity, unitPrice));
    }

    @PostMapping("/goods-receipts")
    @Operation(summary = "Étape 2 : Entrée de Marchandise (Mouvement 101 SAP MM)")
    public ResponseEntity<GoodsReceipt> postGR(@RequestParam String poNumber,
                                               @RequestParam Integer receivedQuantity,
                                               @RequestParam String plantId) {
        return ResponseEntity.ok(p2pService.postGoodsReceipt(poNumber, receivedQuantity, plantId));
    }

    @PostMapping("/invoices")
    @Operation(summary = "Étape 3 : Contrôle Facture (LIV 3-Way Match)")
    public ResponseEntity<Invoice> processInvoice(@RequestParam String poNumber,
                                                  @RequestParam BigDecimal invoicedAmount) {
        return ResponseEntity.ok(p2pService.processInvoice(poNumber, invoicedAmount));
    }

    @GetMapping("/purchase-orders")
    @Operation(summary = "Lister toutes les commandes d'achat")
    public ResponseEntity<List<PurchaseOrder>> getAllPOs() {
        return ResponseEntity.ok(p2pService.getAllPurchaseOrders());
    }
}

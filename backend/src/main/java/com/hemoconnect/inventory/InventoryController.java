package com.hemoconnect.inventory;

import com.hemoconnect.dto.common.PagedResponse;
import com.hemoconnect.entity.enums.InventoryStatus;
import com.hemoconnect.security.CustomUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<BloodInventoryDto> addBatch(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @Valid @RequestBody CreateInventoryBatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(inventoryService.addBatch(principal.getId(), request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<PagedResponse<BloodInventoryDto>> listInventory(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(required = false) InventoryStatus status,
            @RequestParam(required = false) Long hospitalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(inventoryService.getInventory(
                principal, status, hospitalId,
                PageRequest.of(page, Math.min(size, 50), Sort.by(Sort.Direction.ASC, "expiryDate"))));
    }

    @GetMapping("/expiring-soon")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<List<BloodInventoryDto>> getExpiringSoon(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(defaultValue = "3") int days) {
        return ResponseEntity.ok(inventoryService.getExpiringSoon(principal.getId(), days));
    }

    @PatchMapping("/{inventoryId}/quarantine")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<BloodInventoryDto> updateQuarantine(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long inventoryId,
            @Valid @RequestBody QuarantineReleaseRequest request) {
        return ResponseEntity.ok(inventoryService.updateQuarantineStatus(principal.getId(), inventoryId, request));
    }

    @PostMapping("/{inventoryId}/issue")
    @PreAuthorize("hasRole('HOSPITAL')")
    public ResponseEntity<BloodInventoryDto> issueStock(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @PathVariable Long inventoryId,
            @Valid @RequestBody StockIssueRequest request) {
        return ResponseEntity.ok(inventoryService.issueStock(principal.getId(), inventoryId, request));
    }

    @GetMapping("/movements")
    @PreAuthorize("hasAnyRole('HOSPITAL', 'ADMIN')")
    public ResponseEntity<PagedResponse<StockMovementDto>> getMovements(
            @AuthenticationPrincipal CustomUserPrincipal principal,
            @RequestParam(required = false) Long hospitalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(inventoryService.getStockMovements(
                principal, hospitalId, PageRequest.of(page, Math.min(size, 50))));
    }

    @PostMapping("/expiry-sweep")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Integer>> triggerExpirySweep() {
        return ResponseEntity.ok(Map.of("expiredCount", inventoryService.runExpirySweep()));
    }
}

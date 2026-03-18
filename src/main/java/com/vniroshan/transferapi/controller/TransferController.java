package com.vniroshan.transferapi.controller;

import com.vniroshan.transferapi.dto.TransferRequest;
import com.vniroshan.transferapi.dto.TransferResponse;
import com.vniroshan.transferapi.entity.Transfer.TransferStatus;
import com.vniroshan.transferapi.service.TransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/transfers")
@RequiredArgsConstructor
public class TransferController {

    private final TransferService transferService;

    // POST /api/transfers
    @PostMapping
    public ResponseEntity<TransferResponse> create(
            @Valid @RequestBody TransferRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(transferService.createTransfer(request, userDetails.getUsername()));
    }

    // GET /api/transfers
    @GetMapping
    public ResponseEntity<List<TransferResponse>> getAll(
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
            transferService.getUserTransfers(userDetails.getUsername()));
    }

    // GET /api/transfers/{id}
    @GetMapping("/{id}")
    public ResponseEntity<TransferResponse> getById(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
            transferService.getTransferById(id, userDetails.getUsername()));
    }

    // PATCH /api/transfers/{id}/status
    @PatchMapping("/{id}/status")
    public ResponseEntity<TransferResponse> updateStatus(
            @PathVariable String id,
            @RequestParam TransferStatus status,
            @AuthenticationPrincipal UserDetails userDetails) {
        return ResponseEntity.ok(
            transferService.updateStatus(id, status, userDetails.getUsername()));
    }

    // DELETE /api/transfers/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable String id,
            @AuthenticationPrincipal UserDetails userDetails) {
        transferService.deleteTransfer(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();  // 204 No Content
    }
}

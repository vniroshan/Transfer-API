package com.vniroshan.transferapi.service;

import com.vniroshan.transferapi.dto.TransferRequest;
import com.vniroshan.transferapi.dto.TransferResponse;
import com.vniroshan.transferapi.entity.Transfer;
import com.vniroshan.transferapi.entity.Transfer.TransferStatus;
import com.vniroshan.transferapi.exception.TransferNotFoundException;
import com.vniroshan.transferapi.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final TransferRepository transferRepository;

    @Transactional
    public TransferResponse createTransfer(TransferRequest request, String userId) {
        BigDecimal rate = getSimulatedRate(request.getFromCurrency(), request.getToCurrency());
        BigDecimal converted = request.getAmount()
            .multiply(rate)
            .setScale(4, RoundingMode.HALF_UP);

        Transfer transfer = Transfer.builder()
            .userId(userId)
            .amount(request.getAmount())
            .fromCurrency(request.getFromCurrency())
            .toCurrency(request.getToCurrency())
            .exchangeRate(rate)
            .convertedAmount(converted)
            .recipientName(request.getRecipientName())
            .recipientAccount(request.getRecipientAccount())
            .reference(request.getReference())
            .status(TransferStatus.PENDING)
            .build();

        return TransferResponse.from(transferRepository.save(transfer));
    }

    @Cacheable(value = "transfers", key = "'user:' + #userId")
    public List<TransferResponse> getUserTransfers(String userId) {
        return transferRepository
            .findByUserIdOrderByCreatedAtDesc(userId)
            .stream()
            .map(TransferResponse::from)
            .toList();
    }

    @Cacheable(value = "transfer", key = "#id")
    public TransferResponse getTransferById(String id, String userId) {
        Transfer transfer = transferRepository.findById(id)
            .orElseThrow(() -> new TransferNotFoundException(id));

        if (!transfer.getUserId().equals(userId)) {
            throw new TransferNotFoundException(id);
        }
        return TransferResponse.from(transfer);
    }

    @Transactional
    @CacheEvict(value = {"transfer", "transfers"}, allEntries = true)
    public TransferResponse updateStatus(String id, TransferStatus newStatus, String userId) {
        Transfer transfer = transferRepository.findById(id)
            .orElseThrow(() -> new TransferNotFoundException(id));

        if (!transfer.getUserId().equals(userId)) {
            throw new TransferNotFoundException(id);
        }

        transfer.setStatus(newStatus);
        return TransferResponse.from(transferRepository.save(transfer));
    }

    @Transactional
    @CacheEvict(value = {"transfer", "transfers"}, allEntries = true)
    public void deleteTransfer(String id, String userId) {
        Transfer transfer = transferRepository.findById(id)
            .orElseThrow(() -> new TransferNotFoundException(id));

        if (!transfer.getUserId().equals(userId)) {
            throw new TransferNotFoundException(id);
        }

        if (transfer.getStatus() != TransferStatus.PENDING) {
            throw new RuntimeException("Cannot delete a transfer in status: " + transfer.getStatus());
        }

        transferRepository.delete(transfer);
    }
    private BigDecimal getSimulatedRate(String from, String to) {
        if (from.equals(to)) return BigDecimal.ONE;
        if (from.equals("GBP") && to.equals("USD")) return new BigDecimal("1.2700");
        if (from.equals("USD") && to.equals("GBP")) return new BigDecimal("0.7874");
        if (from.equals("GBP") && to.equals("EUR")) return new BigDecimal("1.1700");
        return new BigDecimal("1.0000");   // fallback
    }
}

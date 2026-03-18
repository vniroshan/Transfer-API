package com.vniroshan.transferapi.dto;

import com.vniroshan.transferapi.entity.Transfer.TransferStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransferResponse {
    private String id;
    private BigDecimal amount;
    private String fromCurrency;
    private String toCurrency;
    private BigDecimal exchangeRate;
    private BigDecimal convertedAmount;
    private TransferStatus status;
    private String recipientName;
    private String recipientAccount;
    private String reference;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static TransferResponse from(com.vniroshan.transferapi.entity.Transfer t) {
        return TransferResponse.builder()
            .id(t.getId())
            .amount(t.getAmount())
            .fromCurrency(t.getFromCurrency())
            .toCurrency(t.getToCurrency())
            .exchangeRate(t.getExchangeRate())
            .convertedAmount(t.getConvertedAmount())
            .status(t.getStatus())
            .recipientName(t.getRecipientName())
            .recipientAccount(t.getRecipientAccount())
            .reference(t.getReference())
            .createdAt(t.getCreatedAt())
            .updatedAt(t.getUpdatedAt())
            .build();
    }
}

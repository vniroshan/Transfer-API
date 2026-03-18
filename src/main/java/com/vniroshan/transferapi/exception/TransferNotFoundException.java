package com.vniroshan.transferapi.exception;

public class TransferNotFoundException extends RuntimeException {
    public TransferNotFoundException(String id) {
        super("Transfer not found with id: " + id);
    }
}

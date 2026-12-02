package com.kyc.payments.ftp.util;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public enum FilePaymentProcessingStatus {

    UNKNOWN(-1),
    SUCCESS(0),
    FAILED(1),
    READING_READ(2),
    PARTIAL_COMPLETED(3);

    private final int status;
}

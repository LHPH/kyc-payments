package com.kyc.payments.ftp.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@ToString
public class FilePaymentData {

    private String reference;
    private Double amount;
    private String concept;
    private LocalDateTime date;
}

package com.kyc.payments.ftp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FilePaymentDataWrapper {

    private String fileName;
    private List<FilePaymentData> data;
}

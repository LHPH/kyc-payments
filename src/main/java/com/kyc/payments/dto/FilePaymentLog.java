package com.kyc.payments.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class FilePaymentLog {

    private String fileName;
    private Integer totalRecords;
    private Integer processedRecords;
    private Integer status;
    private String detailStatus;
}

package com.kyc.payments.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "KYC_FILE_PAYMENT_LOG")
@NoArgsConstructor
@AllArgsConstructor
public class KycFilePaymentLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name= "FILE_NAME")
    private String fileName;

    @Column(name= "TOTAL_RECORDS")
    private Integer totalRecords;

    @Column(name= "PROCESSED_RECORDS")
    private Integer processedRecords;

    @Column(name= "STATUS")
    private Integer status;

    @Column(name= "DETAIL_STATUS")
    private String detailStatus;

    @Column(name= "EXECUTION_DATE")
    private LocalDateTime executionDate;
}

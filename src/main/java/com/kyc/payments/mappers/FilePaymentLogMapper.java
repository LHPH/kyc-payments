package com.kyc.payments.mappers;

import com.kyc.payments.dto.FilePaymentLog;
import com.kyc.payments.entity.KycFilePaymentLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FilePaymentLogMapper {

    @Mapping(target = "executionDate", expression = "java(java.time.LocalDateTime.now())")
    KycFilePaymentLog toKycFilePaymentLog(FilePaymentLog filePaymentLog);
}

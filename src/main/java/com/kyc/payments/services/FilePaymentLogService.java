package com.kyc.payments.services;

import com.kyc.payments.dto.FilePaymentLog;
import com.kyc.payments.entity.KycFilePaymentLog;
import com.kyc.payments.mappers.FilePaymentLogMapper;
import com.kyc.payments.repositories.KycFilePaymentLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class FilePaymentLogService {

    @Autowired
    private KycFilePaymentLogRepository kycFilePaymentLogRepository;

    @Autowired
    private FilePaymentLogMapper filePaymentLogMapper;

    public void logFilePayment(FilePaymentLog filePaymentLog) {

        try{
            log.info("Saving in log file payment");
            KycFilePaymentLog kycFilePaymentLog = filePaymentLogMapper.toKycFilePaymentLog(filePaymentLog);
            kycFilePaymentLogRepository.save(kycFilePaymentLog);
            log.info("Saving in log file payment was successful");
        }
        catch(DataAccessException ex){
            log.error(ex.getMessage(), ex);
        }
    }
}

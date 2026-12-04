package com.kyc.payments.ftp.handler;

import com.kyc.core.constants.IntegrationConstants;
import com.kyc.core.exception.KycSoapException;
import com.kyc.payments.ftp.model.FilePaymentData;
import com.kyc.payments.ftp.model.FilePaymentDataWrapper;
import com.kyc.payments.ftp.util.FilePaymentProcessingStatus;
import com.kyc.payments.services.ApplyPaymentAgreementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.integration.core.GenericHandler;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.kyc.payments.constants.AppConstants.ERROR_CODE_007;
import static com.kyc.payments.constants.AppConstants.ERROR_CODE_008;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_DETAIL_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_PROCESSED_RECORDS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_TOTAL_RECORDS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_RECORD_STATUS;
import static com.kyc.payments.constants.AppConstants.SUCCESS;

@Slf4j
@RequiredArgsConstructor
public class ProcessFilePaymentHandler implements GenericHandler<FilePaymentData> {

    private final ApplyPaymentAgreementService applyPaymentAgreementService;

    @Override
    public @Nullable Object handle(FilePaymentData payload, MessageHeaders headers) {

        log.info("{}", payload);

        String recordStatus = SUCCESS;
        try{

            applyPaymentAgreementService.executePaymentAgreement(payload);
            AtomicInteger counter = headers.get(MESSAGE_HEADER_FILE_PROCESSED_RECORDS,AtomicInteger.class);
            if(counter!=null){
                counter.incrementAndGet();
            }
        }
        catch(KycSoapException ex){
            String code = ex.getErrorData().getCode();
            recordStatus = switch (code) {
                case ERROR_CODE_007, ERROR_CODE_008 -> ExceptionUtils.getStackTrace(ex);
                default -> throw ex;
            };
        }

        return MessageBuilder.withPayload(IntegrationConstants.ACK_SUCCESS_CODE)
                .copyHeaders(headers)
                .setHeader(MESSAGE_HEADER_RECORD_STATUS,recordStatus)
                .build();
    }
}

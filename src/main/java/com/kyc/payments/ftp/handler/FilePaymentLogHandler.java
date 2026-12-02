package com.kyc.payments.ftp.handler;

import com.kyc.core.constants.IntegrationConstants;
import com.kyc.payments.dto.FilePaymentLog;
import com.kyc.payments.services.FilePaymentLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.core.GenericHandler;
import org.springframework.integration.file.FileHeaders;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;

import java.util.concurrent.atomic.AtomicInteger;

import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_DETAIL_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_PROCESSED_RECORDS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_TOTAL_RECORDS;

@Slf4j
@RequiredArgsConstructor
public class FilePaymentLogHandler implements GenericHandler<Object> {

    private final FilePaymentLogService filePaymentLogService;

    @Override
    public Object handle(Object payload, MessageHeaders headers){

        String fileName = headers.get(FileHeaders.FILENAME, String.class);
        Integer totalRecords = headers.get(MESSAGE_HEADER_FILE_TOTAL_RECORDS,Integer.class);
        AtomicInteger processedRecords = headers.get(MESSAGE_HEADER_FILE_PROCESSED_RECORDS, AtomicInteger.class);
        Integer status = headers.get(MESSAGE_HEADER_FILE_STATUS,Integer.class);
        String detailStatus = headers.get(MESSAGE_HEADER_FILE_DETAIL_STATUS,String.class);

        FilePaymentLog filePaymentLog = FilePaymentLog.builder()
                .fileName(fileName)
                .totalRecords(totalRecords)
                .processedRecords(processedRecords.get())
                .status(status)
                .detailStatus(detailStatus)
                .build();

        filePaymentLogService.logFilePayment(filePaymentLog);
        return MessageBuilder.withPayload(IntegrationConstants.ACK_SUCCESS_CODE)
                .copyHeaders(headers)
                .build();
    }
}

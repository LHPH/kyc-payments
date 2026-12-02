package com.kyc.payments.ftp.handler;

import com.kyc.payments.ftp.util.FilePaymentProcessingStatus;
import com.kyc.payments.services.FileArchiverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.exception.ExceptionUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.integration.core.GenericHandler;
import org.springframework.integration.file.FileHeaders;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.support.MessageBuilder;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_DETAIL_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_PROCESSED_RECORDS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_TOTAL_RECORDS;

@Slf4j
@RequiredArgsConstructor
public class FileErrorHandler implements GenericHandler<Throwable> {

    private final Path targetDir;
    private final FileArchiverService fileArchiverService;

    @Override
    public @Nullable Object handle(Throwable payload, MessageHeaders headers) {

        log.error(" ", payload);

        String fileName;
        Integer totalRecords;
        AtomicInteger processedRecords;
        String detailStatus = ExceptionUtils.getStackTrace(payload);
        FilePaymentProcessingStatus status = FilePaymentProcessingStatus.UNKNOWN;

        if(payload instanceof MessagingException messagingException){

            MessageHeaders messageHeaders = messagingException.getFailedMessage().getHeaders();
            Optional.ofNullable(findOriginalFile(messagingException))
                    .ifPresent(originalFile ->
                            fileArchiverService.archiveFile(targetDir,originalFile));

            status = FilePaymentProcessingStatus.FAILED;
            fileName = messageHeaders.get(FileHeaders.FILENAME,String.class);
            totalRecords = messageHeaders.get(MESSAGE_HEADER_FILE_TOTAL_RECORDS,Integer.class);
            processedRecords = messageHeaders.get(MESSAGE_HEADER_FILE_PROCESSED_RECORDS, AtomicInteger.class);
        }
        else{
            log.error("No file found", payload);
            fileName = "UNKNOWN";
            totalRecords = 0;
            processedRecords = new AtomicInteger(0);
        }

        return MessageBuilder.withPayload("")
                .copyHeaders(headers)
                .setHeader(FileHeaders.FILENAME,fileName)
                .setHeader(MESSAGE_HEADER_FILE_TOTAL_RECORDS,totalRecords)
                .setHeader(MESSAGE_HEADER_FILE_PROCESSED_RECORDS,processedRecords)
                .setHeader(MESSAGE_HEADER_FILE_STATUS,status.getStatus())
                .setHeader(MESSAGE_HEADER_FILE_DETAIL_STATUS, detailStatus)
                .build();
    }

    private File findOriginalFile(MessagingException ex) {

        return Optional.ofNullable(ex.getFailedMessage())
                .flatMap(failedMessage -> Optional
                        .ofNullable(failedMessage.getHeaders().get(FileHeaders.ORIGINAL_FILE,File.class))
                .or(() -> Optional.of(failedMessage.getPayload())
                        .filter(File.class::isInstance)
                        .map(File.class::cast)))
                .orElse(null);
    }
}

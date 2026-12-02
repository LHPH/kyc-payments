package com.kyc.payments.ftp.aggregates;

import com.kyc.core.constants.IntegrationConstants;
import com.kyc.payments.ftp.util.FilePaymentProcessingStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;
import org.springframework.integration.IntegrationMessageHeaderAccessor;
import org.springframework.integration.aggregator.MessageGroupProcessor;
import org.springframework.integration.store.MessageGroup;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_DETAIL_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_PROCESSED_RECORDS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_TOTAL_RECORDS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_RECORD_STATUS;
import static com.kyc.payments.constants.AppConstants.SUCCESS;

@Slf4j
public class FilePaymentDataAggregate implements MessageGroupProcessor {



    @Override
    public @Nullable Object processMessageGroup(MessageGroup group) {

        MessageHeaders messageHeaders = Objects.requireNonNull(group.getOne()).getHeaders();

        int totalRecords = Objects.requireNonNull(messageHeaders.get(MESSAGE_HEADER_FILE_TOTAL_RECORDS,Integer.class));
        AtomicInteger successCounter = Objects.requireNonNull(messageHeaders.get(MESSAGE_HEADER_FILE_PROCESSED_RECORDS,AtomicInteger.class));
        int successRecords = successCounter.get();

        FilePaymentProcessingStatus fileStatus;
        List<String> details;

        if(totalRecords == successRecords){
            fileStatus = FilePaymentProcessingStatus.SUCCESS;
            details = List.of(SUCCESS);
        }
        else if(successRecords>0){
            fileStatus = FilePaymentProcessingStatus.PARTIAL_COMPLETED;
            details = getDetails(group);
        }
        else{
            fileStatus = FilePaymentProcessingStatus.FAILED;
            details = getDetails(group);
        }
        log.info("The status of the file is {}", fileStatus);

        return MessageBuilder.withPayload(IntegrationConstants.ACK_SUCCESS_CODE)
                .copyHeaders(messageHeaders)
                .setHeader(MESSAGE_HEADER_FILE_STATUS, fileStatus.getStatus())
                .setHeader(MESSAGE_HEADER_FILE_DETAIL_STATUS, StringUtils.join(details,"\n"))
                .build();
    }

    private List<String> getDetails(MessageGroup messageGroup){

        return  messageGroup.getMessages()
                .stream()
                .filter(message -> !SUCCESS.equals(message.getHeaders().get(MESSAGE_HEADER_RECORD_STATUS,String.class)))
                .map(message -> {

                    Integer recordId = message.getHeaders().get(IntegrationMessageHeaderAccessor.SEQUENCE_NUMBER,Integer.class);
                    String detail = message.getHeaders().get(MESSAGE_HEADER_RECORD_STATUS,String.class);
                    return String.format("Record %s: %s",recordId,detail);
                })
                .toList();
    }
}

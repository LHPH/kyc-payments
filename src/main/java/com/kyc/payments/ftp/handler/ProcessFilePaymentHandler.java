package com.kyc.payments.ftp.handler;

import com.kyc.core.constants.IntegrationConstants;
import com.kyc.payments.ftp.model.FilePaymentData;
import com.kyc.payments.ftp.model.FilePaymentDataWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.integration.core.GenericHandler;
import org.springframework.messaging.MessageHeaders;

import java.util.List;

@Slf4j
@RequiredArgsConstructor
public class ProcessFilePaymentHandler implements GenericHandler<FilePaymentDataWrapper> {

    @Override
    public @Nullable Object handle(FilePaymentDataWrapper payload, MessageHeaders headers) {

        log.info("Processing file {} content", payload.getFileName());

        List<FilePaymentData> payments = payload.getData();

        payments.forEach(payment -> {
            log.info("{}", payment);
        });

        return IntegrationConstants.ACK_SUCCESS_CODE;
    }
}

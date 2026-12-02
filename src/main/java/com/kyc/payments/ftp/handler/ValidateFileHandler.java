package com.kyc.payments.ftp.handler;

import com.kyc.core.exception.KycException;
import com.kyc.core.properties.KycMessages;
import com.kyc.core.util.DateUtil;
import com.kyc.core.validation.engine.ValidationRuleEngine;
import com.kyc.core.validation.model.InputData;
import com.kyc.core.validation.model.RuleValidation;
import com.kyc.payments.ftp.model.FilePaymentData;
import com.kyc.payments.ftp.model.FilePaymentDataWrapper;
import com.kyc.payments.ftp.util.FilePaymentProcessingStatus;
import com.kyc.payments.ftp.util.FilePaymentUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.integration.core.GenericHandler;
import org.springframework.integration.file.FileHeaders;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;

import java.util.List;
import java.util.stream.Collectors;

import static com.kyc.payments.constants.AppConstants.ERROR_CODE_009;
import static com.kyc.payments.constants.AppConstants.FILE_PAYMENT_AMOUNT_INDEX;
import static com.kyc.payments.constants.AppConstants.FILE_PAYMENT_CONCEPT_INDEX;
import static com.kyc.payments.constants.AppConstants.FILE_PAYMENT_DATE_INDEX;
import static com.kyc.payments.constants.AppConstants.FILE_PAYMENT_REFERENCE_INDEX;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_STATUS;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_TOTAL_RECORDS;


@Slf4j
@RequiredArgsConstructor
public class ValidateFileHandler implements GenericHandler<String> {

    private final KycMessages kycMessages;
    private final ValidationRuleEngine validationRuleEngine;

    @Override
    public @Nullable Object handle(String payload, MessageHeaders headers) {

        String fileName = (String) headers.get(FileHeaders.FILENAME);
        log.info("fileName = {}", fileName);
        log.info("headers = {}", headers);

        List<FilePaymentData> lines = payload.lines()
                .map(this::mapLine)
                .distinct()
                .collect(Collectors.toList());

        return MessageBuilder.withPayload(new FilePaymentDataWrapper(fileName, lines))
                .copyHeaders(headers)
                .setHeader(MESSAGE_HEADER_FILE_TOTAL_RECORDS,lines.size())
                .setHeader(MESSAGE_HEADER_FILE_STATUS, FilePaymentProcessingStatus.READING_READ)
                .build();
    }

    private FilePaymentData mapLine(String line) {

        String [] parts = validateLineAndGet(line);

        FilePaymentData filePaymentData = new FilePaymentData();
        filePaymentData.setReference(parts[FILE_PAYMENT_REFERENCE_INDEX]);
        filePaymentData.setAmount(Double.parseDouble(parts[FILE_PAYMENT_AMOUNT_INDEX]));
        filePaymentData.setConcept(parts[FILE_PAYMENT_CONCEPT_INDEX]);
        filePaymentData.setDate(DateUtil.stringToLocalDateTime(parts[FILE_PAYMENT_DATE_INDEX],"yyyy-MM-dd HH:mm:ss"));
        return filePaymentData;
    }

    private String [] validateLineAndGet(String line){

        String [] parts = line.split("\\|");

        String reference = parts[FILE_PAYMENT_REFERENCE_INDEX];
        String amount = parts[FILE_PAYMENT_AMOUNT_INDEX];
        String concept = parts[FILE_PAYMENT_CONCEPT_INDEX];
        String date = parts[FILE_PAYMENT_DATE_INDEX];

        checkLine(line,reference,FilePaymentUtil.rulesReference);
        checkLine(line,amount,FilePaymentUtil.rulesAmount);
        checkLine(line,concept,FilePaymentUtil.rulesConcept);
        checkLine(line,date,FilePaymentUtil.rulesDate);

        return parts;
    }

    private void checkLine(String line, String value, List<RuleValidation<String>> rules){

        validationRuleEngine.evaluateRulesGetFirstFailure(rules,new InputData<>(value))
                .ifPresent(result -> {
                    throw KycException.builder()
                            .inputData(line)
                            .outputData(result)
                            .errorData(kycMessages.getMessage(ERROR_CODE_009))
                            .build();
                });
    }
}

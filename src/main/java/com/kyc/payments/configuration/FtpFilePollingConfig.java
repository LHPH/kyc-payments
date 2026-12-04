package com.kyc.payments.configuration;

import com.kyc.core.properties.KycMessages;
import com.kyc.core.validation.engine.ValidationRuleEngine;
import com.kyc.payments.configuration.properties.FtpServerData;
import com.kyc.payments.configuration.properties.FtpServerProperties;
import com.kyc.payments.ftp.aggregates.FilePaymentDataAggregate;
import com.kyc.payments.ftp.handler.FileArchiverHandler;
import com.kyc.payments.ftp.handler.FileErrorHandler;
import com.kyc.payments.ftp.handler.FilePaymentLogHandler;
import com.kyc.payments.ftp.handler.ProcessFilePaymentHandler;
import com.kyc.payments.ftp.handler.ValidateFileHandler;
import com.kyc.payments.ftp.model.FilePaymentDataWrapper;
import com.kyc.payments.services.ApplyPaymentAgreementService;
import com.kyc.payments.services.FileArchiverService;
import com.kyc.payments.services.FilePaymentLogService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.integration.dsl.IntegrationFlow;

import org.springframework.integration.dsl.Pollers;
import org.springframework.integration.file.dsl.Files;
import org.springframework.integration.file.filters.AcceptOnceFileListFilter;
import org.springframework.integration.file.filters.ChainFileListFilter;
import org.springframework.integration.file.filters.FileListFilter;
import org.springframework.integration.file.filters.RecentFileListFilter;
import org.springframework.integration.file.filters.RegexPatternFileListFilter;
import org.springframework.integration.file.transformer.FileToStringTransformer;
import org.springframework.transaction.PlatformTransactionManager;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static com.kyc.payments.constants.AppConstants.KYC_FILE_PAYMENT_ERROR_CHANNEL;
import static com.kyc.payments.constants.AppConstants.MESSAGE_HEADER_FILE_PROCESSED_RECORDS;
import static com.kyc.payments.ftp.util.FilePaymentUtil.FILE_PAYMENT_NAME_PATTERN;

@Configuration
@EnableIntegration
public class FtpFilePollingConfig {

    @Bean
    public FileToStringTransformer fileToStringTransformer() {
        FileToStringTransformer transformer = new FileToStringTransformer();
        transformer.setCharset(StandardCharsets.UTF_8.toString());
        return transformer;
    }

    @Bean
    public ValidateFileHandler validateFileHandler(KycMessages kycMessages){
        return new ValidateFileHandler(kycMessages, new ValidationRuleEngine());
    }

    @Bean
    public ProcessFilePaymentHandler processFilePaymentHandler(ApplyPaymentAgreementService applyPaymentAgreementService){
        return new ProcessFilePaymentHandler(applyPaymentAgreementService);
    }

    @Bean(name = "successfulFileArchiveHandler")
    public FileArchiverHandler successfulFileArchiveHandler(
            FtpServerProperties ftpServerProperties, FileArchiverService fileArchiverService){

        Path targetDir = Path.of(ftpServerProperties.getPaymentAgreement().getProcessedPath());
        return new FileArchiverHandler(targetDir,fileArchiverService);
    }

    @Bean
    public FileErrorHandler fileErrorHandler(
            FtpServerProperties ftpServerProperties, FileArchiverService fileArchiverService){

        Path targetDir = Path.of(ftpServerProperties.getPaymentAgreement().getFailedPath());
        return new FileErrorHandler(targetDir,fileArchiverService);
    }

    @Bean
    public FilePaymentLogHandler filePaymentLogHandler(FilePaymentLogService filePaymentLogService){
        return new FilePaymentLogHandler(filePaymentLogService);
    }

    @Bean
    public FilePaymentDataAggregate filePaymentDataAggregate(){
        return new FilePaymentDataAggregate();
    }

    @Bean
    public IntegrationFlow kycPaymentAgreementFilePollingFlow(
            PlatformTransactionManager transactionManager,
            FtpServerProperties ftpServerProperties,
            FileToStringTransformer fileToStringTransformer,
            ValidateFileHandler validateFileHandler,
            ProcessFilePaymentHandler processFilePaymentHandler,
            FileArchiverHandler successfulFileArchiveHandler,
            FilePaymentDataAggregate filePaymentDataAggregate,
            FilePaymentLogHandler filePaymentLogHandler
    ) {

        FtpServerData ftpServerData = ftpServerProperties.getPaymentAgreement();

        List<FileListFilter<File>> fileListFilters = List.of(
                new RegexPatternFileListFilter(FILE_PAYMENT_NAME_PATTERN),
                new RecentFileListFilter(Duration.ofDays(1)),
                new AcceptOnceFileListFilter<>(1000)
        );

        return IntegrationFlow.from(
                        Files.inboundAdapter(new File(ftpServerData.getPath()))
                                .filter(new ChainFileListFilter<>(fileListFilters))
                                .autoCreateDirectory(false),
                e -> e.poller(
                        Pollers.cron(ftpServerData.getCron())
                                .maxMessagesPerPoll(-1)
                                .transactional(transactionManager)
                                .errorChannel(KYC_FILE_PAYMENT_ERROR_CHANNEL))
                )
                .enrichHeaders(h -> h
                        .headerFunction(MESSAGE_HEADER_FILE_PROCESSED_RECORDS, msg -> new AtomicInteger(0))
                )
                .transform(fileToStringTransformer)
                .handle(validateFileHandler)
                .split(FilePaymentDataWrapper.class,FilePaymentDataWrapper::getData)
                .handle(processFilePaymentHandler)
                .aggregate(a ->
                        a.outputProcessor(filePaymentDataAggregate)
                                .groupTimeout(1000)
                                .sendPartialResultOnExpiry(false)
                )
                .handle(filePaymentLogHandler)
                .handle(successfulFileArchiveHandler)
                .get();
    }

    @Bean
    public IntegrationFlow kycFilePaymentErrorFlow(
            FilePaymentLogHandler filePaymentLogHandler,
            FileErrorHandler fileErrorHandler
    ) {

        return IntegrationFlow.from(KYC_FILE_PAYMENT_ERROR_CHANNEL)
                .handle(fileErrorHandler)
                .handle(filePaymentLogHandler)
                .nullChannel();
    }
}

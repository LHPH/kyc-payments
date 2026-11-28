package com.kyc.payments.configuration;

import com.kyc.core.properties.KycMessages;
import com.kyc.core.validation.engine.ValidationRuleEngine;
import com.kyc.payments.configuration.properties.FtpServerData;
import com.kyc.payments.configuration.properties.FtpServerProperties;
import com.kyc.payments.ftp.handler.FileArchiverHandler;
import com.kyc.payments.ftp.handler.FileErrorHandler;
import com.kyc.payments.ftp.handler.ProcessFilePaymentHandler;
import com.kyc.payments.ftp.handler.ValidateFileHandler;
import com.kyc.payments.services.FileArchiverService;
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

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import static com.kyc.payments.constants.AppConstants.KYC_FILE_PAYMENT_ERROR_CHANNEL;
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
    public ProcessFilePaymentHandler processFilePaymentHandler(){
        return new ProcessFilePaymentHandler();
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
    public IntegrationFlow kycPaymentAgreementFilePollingFlow(
            FtpServerProperties ftpServerProperties,
            FileToStringTransformer fileToStringTransformer,
            ValidateFileHandler validateFileHandler,
            ProcessFilePaymentHandler processFilePaymentHandler,
            FileArchiverHandler successfulFileArchiveHandler
    ) {

        FtpServerData ftpServerData = ftpServerProperties.getPaymentAgreement();

        List<FileListFilter<File>> fileListFilters = List.of(
                new RegexPatternFileListFilter(FILE_PAYMENT_NAME_PATTERN),
                new RecentFileListFilter(Duration.ofDays(10)),
                new AcceptOnceFileListFilter<>(1000)
        );

        return IntegrationFlow.from(
                        Files.inboundAdapter(new File(ftpServerData.getPath()))
                                .filter(new ChainFileListFilter<>(fileListFilters))
                                .autoCreateDirectory(false),
                e -> e.poller(
                        Pollers.cron(ftpServerData.getCron())
                                .maxMessagesPerPoll(-1)
                                .errorChannel(KYC_FILE_PAYMENT_ERROR_CHANNEL))
                )
                .transform(fileToStringTransformer)
                .handle(validateFileHandler)
                .handle(processFilePaymentHandler)
                .handle(successfulFileArchiveHandler)
                .get();
    }

    @Bean
    public IntegrationFlow kycFilePaymentErrorFlow(
            FileErrorHandler fileErrorHandler
    ) {

        return IntegrationFlow.from(KYC_FILE_PAYMENT_ERROR_CHANNEL)
                .handle(fileErrorHandler)
                .get();
    }
}

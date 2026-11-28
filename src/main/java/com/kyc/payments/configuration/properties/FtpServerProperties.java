package com.kyc.payments.configuration.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Setter
@Getter
@Configuration
@ConfigurationProperties("kyc-config.ftp")
public class FtpServerProperties {

    private FtpServerData paymentAgreement;
}

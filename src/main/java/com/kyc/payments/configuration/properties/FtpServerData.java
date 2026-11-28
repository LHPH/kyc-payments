package com.kyc.payments.configuration.properties;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class FtpServerData {

    private String cron;
    private String path;
    private String processedPath;
    private String failedPath;
}

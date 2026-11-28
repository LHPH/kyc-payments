package com.kyc.payments.ftp.handler;

import com.kyc.payments.services.FileArchiverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.integration.core.GenericHandler;
import org.springframework.integration.file.FileHeaders;
import org.springframework.messaging.MessageHeaders;

import java.io.File;
import java.nio.file.Path;

@Slf4j
@RequiredArgsConstructor
public class FileArchiverHandler implements GenericHandler<String> {

    private final Path targetDir;
    private final FileArchiverService fileArchiverService;

    @Override
    public @Nullable Object handle(String payload, MessageHeaders headers) {

        File originalFile = (File) headers.get(FileHeaders.ORIGINAL_FILE);
        log.info("original file = {}", originalFile);
        fileArchiverService.archiveFile(targetDir,originalFile);
        return null;
    }
}

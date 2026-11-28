package com.kyc.payments.ftp.handler;

import com.kyc.payments.services.FileArchiverService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.integration.core.GenericHandler;
import org.springframework.integration.file.FileHeaders;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.MessagingException;

import java.io.File;
import java.nio.file.Path;
import java.util.Optional;

@Slf4j
@RequiredArgsConstructor
public class FileErrorHandler implements GenericHandler<Throwable> {

    private final Path targetDir;
    private final FileArchiverService fileArchiverService;

    @Override
    public @Nullable Object handle(Throwable payload, MessageHeaders headers) {

        log.error(" ", payload);

        if(payload instanceof MessagingException messagingException){

            Optional.ofNullable(findOriginalFile(messagingException))
                    .ifPresent(originalFile ->
                            fileArchiverService.archiveFile(targetDir,originalFile));

        }
        else{
            log.error("No file found", payload);
        }
        return null;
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

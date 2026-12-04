package com.kyc.payments.services;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Slf4j
@Component
public class FileArchiverService {

    public void archiveFile(Path targetDir, File originalFile) {

        if(ObjectUtils.anyNull(targetDir,originalFile)){
            log.warn("Target Directory or File Not Found {} - {}",targetDir,originalFile);
            return;
        }

        try{
            Path targetPath = targetDir.resolve(originalFile.getName());
            Files.move(originalFile.toPath(),targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("moving successful = {}", targetPath);
        }
        catch(Exception ex){
            log.error(ex.getMessage(),ex);
        }
    }
}

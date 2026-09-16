package com.easyes.easyes_api.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "app.storage")
public class StorageProperties {

    private String root = "./storage";
    private DocumentsConfig  documents = new DocumentsConfig();

    @Data
    public static class DocumentsConfig {
        private Long maxSize = 10485760L; //10 MB
        private List<String> allowTypes = List.of("pdf", "jpg", "jpeg", "png", "gif", "bmp");
        private Integer maxFilesPerTransaction = 5;
    }
}

package com.interviewhub.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@ConfigurationProperties(prefix = "app")
@Getter
@Setter
public class AppProperties {
    private Jwt jwt = new Jwt();
    private OAuth2 oauth2 = new OAuth2();
    private External external = new External();

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long expirationMs;
        private long refreshExpirationMs;
    }

    @Getter
    @Setter
    public static class OAuth2 {
        private Github github = new Github();
        private Google google = new Google();

        @Getter
        @Setter
        public static class Github {
            private String clientId;
            private String clientSecret;
            private String redirectUri;
        }

        @Getter
        @Setter
        public static class Google {
            private String clientId;
            private String clientSecret;
            private String redirectUri;
        }
    }

    @Getter
    @Setter
    public static class External {
        private String ollamaUrl;
        private String groqApiKey;
        private String fileUploadPath;
        private long maxFileSize;
        private String ollamaModel = "llama2";
        private String groqModel = "llama-3.1-8b-instant";
        private List<String> allowedOrigins = List.of("http://localhost:3000", "http://localhost:5173");
    }
}

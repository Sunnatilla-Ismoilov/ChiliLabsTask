package com.example.avatars.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private String baseUrl = "http://localhost:3000";
    private final Uploads uploads = new Uploads();
    private final Jwt jwt = new Jwt();

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public Uploads getUploads() {
        return uploads;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public static class Uploads {
        private String dir = "./uploads";
        private long maxAvatarBytes = 5 * 1024 * 1024;

        public String getDir() {
            return dir;
        }

        public void setDir(String dir) {
            this.dir = dir;
        }

        public long getMaxAvatarBytes() {
            return maxAvatarBytes;
        }

        public void setMaxAvatarBytes(long maxAvatarBytes) {
            this.maxAvatarBytes = maxAvatarBytes;
        }
    }

    public static class Jwt {
        private String accessSecret;
        private String refreshSecret;
        private long accessTtlSeconds = 900;
        private long refreshTtlSeconds = 2592000;

        public String getAccessSecret() {
            return accessSecret;
        }

        public void setAccessSecret(String accessSecret) {
            this.accessSecret = accessSecret;
        }

        public String getRefreshSecret() {
            return refreshSecret;
        }

        public void setRefreshSecret(String refreshSecret) {
            this.refreshSecret = refreshSecret;
        }

        public long getAccessTtlSeconds() {
            return accessTtlSeconds;
        }

        public void setAccessTtlSeconds(long accessTtlSeconds) {
            this.accessTtlSeconds = accessTtlSeconds;
        }

        public long getRefreshTtlSeconds() {
            return refreshTtlSeconds;
        }

        public void setRefreshTtlSeconds(long refreshTtlSeconds) {
            this.refreshTtlSeconds = refreshTtlSeconds;
        }
    }
}

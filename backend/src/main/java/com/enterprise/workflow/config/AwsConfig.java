package com.enterprise.workflow.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.sns.SnsClient;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Configuration
@Profile("aws")
public class AwsConfig {

    private String getEnvOrProperty(String key, String propValue) {
        if (propValue != null && !propValue.isEmpty() && !"YOUR_ACCESS_KEY".equals(propValue) && !"YOUR_SECRET_KEY".equals(propValue)) {
            return propValue;
        }
        // Fallback to .env file loader
        try {
            Path path = Paths.get(".env");
            if (!Files.exists(path)) {
                path = Paths.get("backend", ".env");
            }
            if (Files.exists(path)) {
                List<String> lines = Files.readAllLines(path);
                for (String line : lines) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                        continue;
                    }
                    if (trimmed.contains("=")) {
                        int index = trimmed.indexOf("=");
                        String k = trimmed.substring(0, index).trim();
                        String v = trimmed.substring(index + 1).trim();
                        if (k.equals(key)) {
                            if (v.startsWith("\"") && v.endsWith("\"") && v.length() >= 2) {
                                v = v.substring(1, v.length() - 1);
                            }
                            if (v.startsWith("'") && v.endsWith("'") && v.length() >= 2) {
                                v = v.substring(1, v.length() - 1);
                            }
                            return v;
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        
        String sysEnv = System.getenv(key);
        if (sysEnv != null) return sysEnv;
        return System.getProperty(key);
    }

    @Value("${aws.access-key:}")
    private String rawAccessKey;

    @Value("${aws.secret-key:}")
    private String rawSecretKey;

    @Value("${aws.region:us-east-1}")
    private String rawRegion;

    private StaticCredentialsProvider getCredentialsProvider() {
        String accessKey = getEnvOrProperty("AWS_ACCESS_KEY_ID", rawAccessKey);
        if (accessKey == null || accessKey.isEmpty()) {
            accessKey = getEnvOrProperty("GEMINI_API_KEY", ""); // fallback mock/key or empty
        }
        String secretKey = getEnvOrProperty("AWS_SECRET_ACCESS_KEY", rawSecretKey);
        if (secretKey == null || secretKey.isEmpty()) {
            secretKey = "mockSecretKey";
        }
        return StaticCredentialsProvider.create(
                AwsBasicCredentials.create(accessKey, secretKey)
        );
    }

    private Region getAwsRegion() {
        String region = getEnvOrProperty("AWS_REGION", rawRegion);
        if (region == null || region.isEmpty()) {
            region = "us-east-1";
        }
        return Region.of(region);
    }

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .region(getAwsRegion())
                .credentialsProvider(getCredentialsProvider())
                .build();
    }

    @Bean
    public S3Presigner s3Presigner() {
        return S3Presigner.builder()
                .region(getAwsRegion())
                .credentialsProvider(getCredentialsProvider())
                .build();
    }

    @Bean
    public DynamoDbClient dynamoDbClient() {
        return DynamoDbClient.builder()
                .region(getAwsRegion())
                .credentialsProvider(getCredentialsProvider())
                .build();
    }

    @Bean
    public DynamoDbEnhancedClient dynamoDbEnhancedClient(DynamoDbClient client) {
        return DynamoDbEnhancedClient.builder()
                .dynamoDbClient(client)
                .build();
    }

    @Bean
    public SnsClient snsClient() {
        return SnsClient.builder()
                .region(getAwsRegion())
                .credentialsProvider(getCredentialsProvider())
                .build();
    }

    @Bean
    public org.springframework.transaction.PlatformTransactionManager transactionManager() {
        return new org.springframework.transaction.support.AbstractPlatformTransactionManager() {
            @Override
            protected Object doGetTransaction() {
                return new Object();
            }

            @Override
            protected void doBegin(Object transaction, org.springframework.transaction.TransactionDefinition definition) {}

            @Override
            protected void doCommit(org.springframework.transaction.support.DefaultTransactionStatus status) {}

            @Override
            protected void doRollback(org.springframework.transaction.support.DefaultTransactionStatus status) {}
        };
    }
}

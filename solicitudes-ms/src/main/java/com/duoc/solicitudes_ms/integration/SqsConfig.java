package com.duoc.solicitudes_ms.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsClient;

@Configuration
@ConditionalOnProperty(name = "aws.sqs.enabled", havingValue = "true")
public class SqsConfig {

    @Bean(destroyMethod = "close")
    SqsClient sqsClient(@Value("${aws.region}") String region) {
        return SqsClient.builder()
                .region(Region.of(region))
                .build();
    }
}

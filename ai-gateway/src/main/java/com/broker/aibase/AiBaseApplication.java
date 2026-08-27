package com.broker.aibase;

import com.broker.aibase.config.AiBaseProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AiBaseProperties.class)
public class AiBaseApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiBaseApplication.class, args);
    }
}

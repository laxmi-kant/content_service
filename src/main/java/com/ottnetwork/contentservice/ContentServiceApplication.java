package com.ottnetwork.contentservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {
        "com.ottnetwork.contentservice",
        "com.ottnetwork.common",
        "com.ottnetwork.security",
        "com.ottnetwork.kafka"
})
public class ContentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ContentServiceApplication.class, args);
    }
}

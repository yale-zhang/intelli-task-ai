package com.intellitask;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class IntelliTaskApplication {

    public static void main(String[] args) {
        SpringApplication.run(IntelliTaskApplication.class, args);
    }

}
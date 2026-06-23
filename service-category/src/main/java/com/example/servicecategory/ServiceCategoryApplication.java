package com.example.servicecategory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class ServiceCategoryApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceCategoryApplication.class, args);
    }

}

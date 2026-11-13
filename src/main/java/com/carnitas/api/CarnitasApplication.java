package com.carnitas.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CarnitasApplication {

    public static void main(String[] args) {
        SpringApplication.run(CarnitasApplication.class, args);
    }
}

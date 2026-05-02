package org.example.hospitalizationservice;

import org.springframework.boot.SpringApplication;

public class TestHospitalizationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.from(HospitalizationServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}

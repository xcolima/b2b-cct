package com.colima.cct;

import org.springframework.boot.SpringApplication;

public class TestB2bCctApplication {

    public static void main(String[] args) {
        SpringApplication.from(B2bCctApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}

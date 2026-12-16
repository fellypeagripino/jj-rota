package com.jjpublicidade.jjrota;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JjrotaApplication {

    public static void main(String[] args) {
        // Garante o banco certo, mesmo se o application.properties do target estiver desatualizado
        System.setProperty("spring.mongodb.uri", "mongodb://localhost:27017/jjrota");
        System.setProperty("spring.data.mongodb.uri", "mongodb://localhost:27017/jjrota");
        SpringApplication.run(JjrotaApplication.class, args);
    }
}

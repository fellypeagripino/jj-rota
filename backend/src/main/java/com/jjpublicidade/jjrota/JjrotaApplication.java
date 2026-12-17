package com.jjpublicidade.jjrota;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class JjrotaApplication {

	public static void main(String[] args) {
		// Endereço do banco: na nuvem vem da variável MONGODB_URI; no PC usa o banco local
		String uri = System.getenv().getOrDefault("MONGODB_URI", "mongodb://localhost:27017/jjrota");
		System.setProperty("spring.mongodb.uri", uri);
		System.setProperty("spring.data.mongodb.uri", uri);
		SpringApplication.run(JjrotaApplication.class, args);
	}
}

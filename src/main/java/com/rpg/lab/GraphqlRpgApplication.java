package com.rpg.lab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class GraphqlRpgApplication {

	static void main(String[] args) {
		SpringApplication.run(GraphqlRpgApplication.class, args);
	}

}

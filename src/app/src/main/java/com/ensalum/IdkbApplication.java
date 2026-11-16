package com.ensalum;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class  IdkbApplication {

	public static void main(String[] args) {
		SpringApplication.run(IdkbApplication.class, args);
	}

}

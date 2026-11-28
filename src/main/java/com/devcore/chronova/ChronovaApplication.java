package com.devcore.chronova;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ChronovaApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChronovaApplication.class, args);
	}

}

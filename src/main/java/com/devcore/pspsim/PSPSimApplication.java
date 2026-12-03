package com.devcore.pspsim;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class PSPSimApplication {

	public static void main(String[] args) {
		SpringApplication.run(PSPSimApplication.class, args);
	}

}

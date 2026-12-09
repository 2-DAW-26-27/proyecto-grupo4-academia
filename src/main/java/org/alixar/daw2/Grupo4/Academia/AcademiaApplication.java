package org.alixar.daw2.Grupo4.Academia;

import org.alixar.daw2.Grupo4.Academia.config.DotenvConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AcademiaApplication {

	public static void main(String[] args) {
		DotenvConfig.load();
		SpringApplication.run(AcademiaApplication.class, args);
	}

}

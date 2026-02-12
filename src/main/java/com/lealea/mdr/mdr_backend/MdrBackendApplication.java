package com.lealea.mdr.mdr_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MdrBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(MdrBackendApplication.class, args);
	}

}

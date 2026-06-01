package com.picdict.vocabservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class VocabServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(VocabServiceApplication.class, args);
	}

}

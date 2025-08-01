package com.HCL;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan("com.HCL")
public class SpringRestMultipleEntityApplication {

	public static void main(String[] args) {
		SpringApplication.run(SpringRestMultipleEntityApplication.class, args);
	}

}

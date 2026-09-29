package com.example.blogdb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BlogdbApplication {

	public static void main(String[] args) {
		SpringApplication.run(BlogdbApplication.class, args);
	}

}

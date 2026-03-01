package com.jinjin.oauth2server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@Slf4j
public class Oauth2serverApplication {

	public static void main(String[] args) {
		SpringApplication.run(Oauth2serverApplication.class, args);
		log.info("\n\n---------------------------- JJ OAuth2 Authorization Server started ----------------------------\n");
	}

}
package com.jinjin.kpcausserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@Slf4j
public class kpcausserverApplication {

	public static void main(String[] args) {
		SpringApplication.run(kpcausserverApplication.class, args);
		log.info("\n\n---------------------------- KPC Authorization Server started ----------------------------\n");
	}

}
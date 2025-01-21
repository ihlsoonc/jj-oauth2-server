package com.jinjin.kpcloginserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class kpcloginserverApplication {

	private static final Logger logger = LoggerFactory.getLogger(kpcloginserverApplication.class);
	public static void main(String[] args) {
		SpringApplication.run(kpcloginserverApplication.class, args);
		logger.info("\n\n---------------------------- KPC Login Server started ----------------------------\n");
	}

}
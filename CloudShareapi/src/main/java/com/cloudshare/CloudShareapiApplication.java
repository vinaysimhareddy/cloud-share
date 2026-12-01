package com.cloudshare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CloudShareapiApplication {

	public static void main(String[] args) {
		System.setProperty("java.net.preferIPv6Addresses", "true");
		SpringApplication.run(CloudShareapiApplication.class, args);
	}

}

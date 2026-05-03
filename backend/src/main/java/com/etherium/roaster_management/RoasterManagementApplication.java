package com.etherium.roaster_management;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class RoasterManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(RoasterManagementApplication.class, args);
	}


}

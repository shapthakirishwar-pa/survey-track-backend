package com.pod2.isfcs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ISFCSApplication {
	public static void main(String[] args) {
        SpringApplication.run(ISFCSApplication.class, args);
	}
}

package com.hgd.wedding;

import org.springframework.boot.SpringApplication;

public class TestWeddingApplication {

	public static void main(String[] args) {
		SpringApplication.from(WeddingApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

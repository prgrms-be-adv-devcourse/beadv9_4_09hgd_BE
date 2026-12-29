package com.wedding.groupbuy;

import org.springframework.boot.SpringApplication;

public class TestGroupbuyApplication {

	public static void main(String[] args) {
		SpringApplication.from(GroupbuyApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

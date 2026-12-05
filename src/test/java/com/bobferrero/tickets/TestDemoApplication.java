package com.bobferrero.tickets;

import org.springframework.boot.SpringApplication;

public class TestDemoApplication {

	public static void main(String[] args) {
		SpringApplication.from(TicketApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

package com.kakiang.StockWeb;

import org.springframework.boot.SpringApplication;

public class TestStockWebApplication {

	public static void main(String[] args) {
		SpringApplication.from(StockWebApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}

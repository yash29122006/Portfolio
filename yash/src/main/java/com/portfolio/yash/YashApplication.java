
package com.portfolio.yash;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class YashApplication {

	public static void main(String[] args) {
		SpringApplication.run(YashApplication.class, args);
	}
}

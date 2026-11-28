package com.prashant.splitwise;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.TimeZone;

@SpringBootApplication
public class SplitwiseApplication {

	public static void main(String[] args) {

		/*Must run BEFORE SpringApplication.run so every component (Hikari,
        Hibernate, Jackson, schedulers, logging) starts in UTC.
        Covers launching from IntelliJ's green Run button, which does not
        use the -Duser.timezone=UTC flag configured in build.gradle.*/
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));

		SpringApplication.run(SplitwiseApplication.class, args);
	}

}

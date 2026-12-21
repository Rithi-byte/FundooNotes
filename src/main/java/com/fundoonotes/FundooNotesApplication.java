package com.fundoonotes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

/*
Create the Spring Boot project and set up the package structure.
Configure the database and JPA settings in application.properties or application.yml.
*/
@SpringBootApplication
@EnableCaching          // turns on @Cacheable, @CachePut and @CacheEvict
@EnableScheduling       // runs the reminder checker every minute
public class FundooNotesApplication {

    public static void main(String[] args) {
        SpringApplication.run(FundooNotesApplication.class, args);
    }
}

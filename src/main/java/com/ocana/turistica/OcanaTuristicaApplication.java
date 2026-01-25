package com.ocana.turistica;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;

@SpringBootApplication(exclude = {RedisAutoConfiguration.class})
public class OcanaTuristicaApplication {

    public static void main(String[] args) {
        SpringApplication.run(OcanaTuristicaApplication.class, args);
    }
}


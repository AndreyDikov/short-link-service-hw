package ru.sf.slsapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@EnableScheduling
@SpringBootApplication
public class SlsApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SlsApiApplication.class, args);
    }

}

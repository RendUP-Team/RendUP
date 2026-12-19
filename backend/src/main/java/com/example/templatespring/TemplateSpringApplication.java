package com.example.templatespring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TemplateSpringApplication {
  public static void main(String[] args) {
    SpringApplication.run(TemplateSpringApplication.class, args);
  }
}


package com.astrix.orderflow.order;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
/** Starts order intake and its transactional outbox publisher. */
@SpringBootApplication @EnableScheduling public class OrderApplication{public static void main(String[] args){SpringApplication.run(OrderApplication.class,args);}}
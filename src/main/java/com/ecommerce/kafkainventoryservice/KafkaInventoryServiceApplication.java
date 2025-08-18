package com.ecommerce.kafkainventoryservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class KafkaInventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(KafkaInventoryServiceApplication.class, args);
    }

}

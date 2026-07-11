package dev.ngdangkietswe;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * @author ngdangkietswe
 * @since 7/3/26
 */
@SpringBootApplication
public class MetadataConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetadataConsumerApplication.class, args);
        System.out.println("Metadata Consumer is running...");
    }
}
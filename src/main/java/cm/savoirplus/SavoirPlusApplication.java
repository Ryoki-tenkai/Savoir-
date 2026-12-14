package cm.savoirplus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/**
 * Point d'entrée principal du monolithe modulaire Savoir+.
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class SavoirPlusApplication {

    public static void main(String[] args) {
        SpringApplication.run(SavoirPlusApplication.class, args);
    }
}

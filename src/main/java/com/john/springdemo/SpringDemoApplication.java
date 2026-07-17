package com.john.springdemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ============================================================================
 * APPLICATION ENTRY POINT
 * ============================================================================
 *
 * WHY this class exists:
 * Every Spring Boot application needs a single "bootstrap" class that starts
 * the embedded server (Tomcat), builds the Spring "Application Context"
 * (the container that holds and wires all your beans), and triggers
 * auto-configuration.
 *
 * WHY @SpringBootApplication:
 * This is a convenience annotation that bundles three annotations together:
 *
 *   1. @Configuration      -> marks this class as a source of bean definitions.
 *   2. @EnableAutoConfiguration -> tells Spring Boot to auto-configure beans
 *                             based on the JARs on the classpath. Because
 *                             spring-boot-starter-data-jpa and the MySQL driver
 *                             are present, Spring wires up a DataSource,
 *                             an EntityManager, and a transaction manager for you.
 *   3. @ComponentScan      -> scans THIS package (com.john.springdemo) and all
 *                             sub-packages for @Component/@Service/@Repository/
 *                             @RestController classes and registers them as beans.
 *
 * KEY TAKEAWAY for juniors:
 * The package location of this class matters. Component scanning starts here,
 * so all your layers (controllers, service, repository) live UNDER this package
 * on purpose — otherwise Spring would never discover them.
 */
@SpringBootApplication
public class SpringDemoApplication {

    public static void main(String[] args) {
        // SpringApplication.run(...) does the heavy lifting:
        //  - creates the ApplicationContext (the IoC container)
        //  - performs component scanning + auto-configuration
        //  - starts the embedded web server on the configured port (8080)
        SpringApplication.run(SpringDemoApplication.class, args);
    }

}

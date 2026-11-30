package aula.microservicos.configserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.config.server.EnableConfigServer;

// MS 4 - Spring Cloud Config Server
// Centraliza as configuracoes (porta, Kafka e H2) dos demais microsservicos.
// Consultar, por exemplo: http://localhost:8888/ticket-service/default
@SpringBootApplication
@EnableConfigServer
public class ConfigServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(ConfigServerApplication.class, args);
	}
}

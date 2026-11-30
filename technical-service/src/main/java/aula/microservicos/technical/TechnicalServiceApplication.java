package aula.microservicos.technical;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

// MS 2 - Atendimento Tecnico (technical-service)
// Consome a fila chamado-tecnico e simula o encaminhamento para a equipe tecnica.
@OpenAPIDefinition(info = @Info(title = "technical-service - Atendimento Tecnico", version = "1.0",
		description = "Chamados tecnicos recebidos pela fila chamado-tecnico"))
@SpringBootApplication
public class TechnicalServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TechnicalServiceApplication.class, args);
	}
}

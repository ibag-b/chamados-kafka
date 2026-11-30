package aula.microservicos.ticket;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

// MS 1 - Atendimento e Triagem (ticket-service)
// Ponto de entrada do sistema: recebe o chamado, grava no banco proprio e
// encaminha para a fila Kafka da categoria (chamado-tecnico / chamado-financeiro).
@OpenAPIDefinition(info = @Info(title = "ticket-service - Atendimento e Triagem", version = "1.0",
		description = "Abertura, consulta e historico de chamados"))
@SpringBootApplication
public class TicketServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(TicketServiceApplication.class, args);
	}
}

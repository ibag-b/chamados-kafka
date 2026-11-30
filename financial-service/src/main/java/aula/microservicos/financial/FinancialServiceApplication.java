package aula.microservicos.financial;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

// MS 3 - Atendimento Financeiro (financial-service)
// Consome a fila chamado-financeiro e guarda os dados da fatura do chamado.
@OpenAPIDefinition(info = @Info(title = "financial-service - Atendimento Financeiro", version = "1.0",
		description = "Chamados financeiros recebidos pela fila chamado-financeiro"))
@SpringBootApplication
public class FinancialServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(FinancialServiceApplication.class, args);
	}
}

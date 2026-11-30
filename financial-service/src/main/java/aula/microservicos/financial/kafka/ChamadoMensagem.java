package aula.microservicos.financial.kafka;

// Mensagem recebida da fila chamado-financeiro (JSON enviado pelo ticket-service)
public record ChamadoMensagem(Long id, String nomeCliente, String descricao) {
}

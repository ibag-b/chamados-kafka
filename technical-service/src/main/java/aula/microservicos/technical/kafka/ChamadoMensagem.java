package aula.microservicos.technical.kafka;

// Mensagem recebida da fila chamado-tecnico (JSON enviado pelo ticket-service)
public record ChamadoMensagem(Long id, String nomeCliente, String descricao) {
}

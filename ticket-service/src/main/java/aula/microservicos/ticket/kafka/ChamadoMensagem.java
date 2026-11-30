package aula.microservicos.ticket.kafka;

// Mensagem publicada na fila: somente id, nome do cliente e descricao do problema
// (conforme o enunciado). Serializada em JSON pelo JacksonJsonSerializer.
public record ChamadoMensagem(Long id, String nomeCliente, String descricao) {
}

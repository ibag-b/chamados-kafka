package aula.microservicos.ticket.kafka;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import aula.microservicos.ticket.chamado.Categoria;

// Produtor Kafka: faz a TRIAGEM, escolhendo a fila pela categoria do chamado
//   TECNICO    -> chamado-tecnico
//   FINANCEIRO -> chamado-financeiro
@Service
public class ChamadoProducer {

    private static final Logger log = LoggerFactory.getLogger(ChamadoProducer.class);

    private final KafkaTemplate<String, ChamadoMensagem> kafkaTemplate;

    @Value("${topico.chamado.tecnico}")
    private String topicoTecnico;

    @Value("${topico.chamado.financeiro}")
    private String topicoFinanceiro;

    public ChamadoProducer(KafkaTemplate<String, ChamadoMensagem> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    // devolve o nome da fila correspondente a categoria
    public String topicoDa(Categoria categoria) {
        return categoria == Categoria.TECNICO ? topicoTecnico : topicoFinanceiro;
    }

    public CompletableFuture<SendResult<String, ChamadoMensagem>> enviar(Categoria categoria, ChamadoMensagem mensagem) {

        String topico = topicoDa(categoria);

        // a chave da mensagem e o id do chamado
        return kafkaTemplate.send(topico, String.valueOf(mensagem.id()), mensagem)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        log.error("Erro ao enviar chamado {} para a fila {}", mensagem.id(), topico, exception);
                    } else {
                        log.info("Chamado enviado: {}", mensagem);
                        log.info("Topico: {} | Particao: {} | Offset: {}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}

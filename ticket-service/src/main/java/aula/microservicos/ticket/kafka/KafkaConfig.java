package aula.microservicos.ticket.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

// Cria os dois topicos (filas) no Kafka ao subir o ticket-service.
// Os nomes vem do config-server (topico.chamado.tecnico / topico.chamado.financeiro).
@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic topicoTecnico(@Value("${topico.chamado.tecnico}") String nome) {
        return TopicBuilder.name(nome)
                .partitions(1)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic topicoFinanceiro(@Value("${topico.chamado.financeiro}") String nome) {
        return TopicBuilder.name(nome)
                .partitions(1)
                .replicas(1)
                .build();
    }
}

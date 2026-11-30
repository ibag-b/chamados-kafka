package aula.microservicos.technical.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import aula.microservicos.technical.chamado.ChamadoTecnico;
import aula.microservicos.technical.chamado.ChamadoTecnicoRepository;

// Consumidor da fila chamado-tecnico.
// Ao chegar uma mensagem, grava o chamado tecnico no banco local somente com
// id, nomeCliente e descricao; os demais campos sao preenchidos depois via PUT.
@Service
public class ChamadoTecnicoConsumer {

    private static final Logger log = LoggerFactory.getLogger(ChamadoTecnicoConsumer.class);

    private final ChamadoTecnicoRepository repo;

    public ChamadoTecnicoConsumer(ChamadoTecnicoRepository repo) {
        this.repo = repo;
    }

    @KafkaListener(topics = "${topico.chamado.tecnico}")
    public void consumir(ChamadoMensagem mensagem) {

        log.info("Chamado tecnico recebido: {}", mensagem);

        // se a mesma mensagem for entregue de novo, nao sobrescreve o que a equipe ja preencheu
        if (repo.existsById(mensagem.id())) {
            log.info("Chamado tecnico {} ja registrado - mensagem ignorada", mensagem.id());
            return;
        }

        ChamadoTecnico chamado = new ChamadoTecnico();
        chamado.id = mensagem.id();
        chamado.nomeCliente = mensagem.nomeCliente();
        chamado.descricao = mensagem.descricao();
        repo.save(chamado);

        // simulacao do encaminhamento para a equipe tecnica
        log.info("Chamado {} encaminhado para a equipe tecnica", chamado.id);
    }
}

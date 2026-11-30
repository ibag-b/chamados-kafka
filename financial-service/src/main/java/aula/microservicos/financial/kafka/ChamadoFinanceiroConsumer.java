package aula.microservicos.financial.kafka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import aula.microservicos.financial.chamado.ChamadoFinanceiro;
import aula.microservicos.financial.chamado.ChamadoFinanceiroRepository;

// Consumidor da fila chamado-financeiro.
// Grava o chamado com id, nomeCliente e descricao; os dados da fatura sao
// preenchidos depois via PUT /api/chamados/financeiro/{id}.
@Service
public class ChamadoFinanceiroConsumer {

    private static final Logger log = LoggerFactory.getLogger(ChamadoFinanceiroConsumer.class);

    private final ChamadoFinanceiroRepository repo;

    public ChamadoFinanceiroConsumer(ChamadoFinanceiroRepository repo) {
        this.repo = repo;
    }

    @KafkaListener(topics = "${topico.chamado.financeiro}")
    public void consumir(ChamadoMensagem mensagem) {

        log.info("Chamado financeiro recebido: {}", mensagem);

        // se a mesma mensagem for entregue de novo, nao sobrescreve o que ja foi preenchido
        if (repo.existsById(mensagem.id())) {
            log.info("Chamado financeiro {} ja registrado - mensagem ignorada", mensagem.id());
            return;
        }

        ChamadoFinanceiro chamado = new ChamadoFinanceiro();
        chamado.id = mensagem.id();
        chamado.nomeCliente = mensagem.nomeCliente();
        chamado.descricao = mensagem.descricao();
        repo.save(chamado);

        log.info("Chamado {} encaminhado para o setor financeiro", chamado.id);
    }
}

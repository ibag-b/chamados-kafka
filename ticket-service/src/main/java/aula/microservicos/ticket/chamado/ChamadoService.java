package aula.microservicos.ticket.chamado;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import aula.microservicos.ticket.kafka.ChamadoMensagem;
import aula.microservicos.ticket.kafka.ChamadoProducer;

// Regras do ticket-service: registrar o chamado, encaminhar para a fila e
// manter o historico de eventos
@Service
public class ChamadoService {

    private final ChamadoRepository chamados;
    private final HistoricoRepository historico;
    private final ChamadoProducer producer;

    public ChamadoService(ChamadoRepository chamados, HistoricoRepository historico, ChamadoProducer producer) {
        this.chamados = chamados;
        this.historico = historico;
        this.producer = producer;
    }

    public Chamado abrir(ChamadoRequest dados) {

        // 1) registra o chamado no banco proprio
        Chamado chamado = new Chamado();
        chamado.nomeCliente = dados.nomeCliente;
        chamado.email = dados.email;
        chamado.telefone = dados.telefone;
        chamado.categoria = dados.categoria;
        chamado.descricao = dados.descricao;
        chamado.status = StatusChamado.ABERTO;
        chamado.dataAbertura = LocalDateTime.now();
        chamado = chamados.save(chamado);

        historico.save(new HistoricoChamado(chamado.id, "ABERTO",
                "Chamado aberto na categoria " + chamado.categoria));

        // 2) encaminha para a fila da categoria (id, nome do cliente e descricao)
        Long id = chamado.id;
        String topico = producer.topicoDa(chamado.categoria);
        ChamadoMensagem mensagem = new ChamadoMensagem(chamado.id, chamado.nomeCliente, chamado.descricao);

        producer.enviar(chamado.categoria, mensagem)
                .whenComplete((result, exception) -> {
                    if (exception != null) {
                        historico.save(new HistoricoChamado(id, "FALHA_ENCAMINHAMENTO",
                                "Erro ao enviar para a fila " + topico + ": " + exception.getMessage()));
                    } else {
                        historico.save(new HistoricoChamado(id, "ENCAMINHADO",
                                "Encaminhado para a fila " + topico));
                    }
                });

        return chamado;
    }

    public Chamado consultar(Long id) {
        return chamados.findById(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));
    }

    public Iterable<Chamado> listar() {
        return chamados.findAll();
    }

    public List<HistoricoChamado> historico(Long id) {
        consultar(id); // 404 se o chamado nao existir
        return historico.findByChamadoIdOrderByDataHoraAscIdAsc(id);
    }

    // extra: permite levar o chamado ao status FECHADO
    public Chamado fechar(Long id) {
        Chamado chamado = consultar(id);
        if (chamado.status != StatusChamado.FECHADO) {
            chamado.status = StatusChamado.FECHADO;
            chamado = chamados.save(chamado);
            historico.save(new HistoricoChamado(id, "FECHADO", "Chamado fechado"));
        }
        return chamado;
    }
}

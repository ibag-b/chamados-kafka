package aula.microservicos.ticket.chamado;

import java.util.List;

import org.springframework.data.repository.CrudRepository;

public interface HistoricoRepository extends CrudRepository<HistoricoChamado, Long> {

    // historico de um chamado em ordem cronologica
    List<HistoricoChamado> findByChamadoIdOrderByDataHoraAscIdAsc(Long chamadoId);
}

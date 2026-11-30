package aula.microservicos.ticket.chamado;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Cada linha registra um evento na vida do chamado
// (abertura, encaminhamento para a fila, falha no envio, fechamento)
@Schema(name = "HistoricoChamado", description = "Evento registrado no historico do chamado")
@Entity
@Table(name = "TAB_HISTORICO_CHAMADO")
public class HistoricoChamado {

    @Schema(description = "Identificador do evento", example = "1")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Schema(description = "Id do chamado", example = "1")
    @Column(nullable = false)
    public Long chamadoId;

    @Schema(description = "Data e hora do evento", example = "2026-11-30T19:30:00")
    public LocalDateTime dataHora;

    @Schema(description = "Tipo do evento", example = "ENCAMINHADO")
    public String evento;

    @Schema(description = "Detalhe do evento", example = "Encaminhado para a fila chamado-tecnico")
    @Column(length = 1000)
    public String detalhe;

    public HistoricoChamado() {
    }

    public HistoricoChamado(Long chamadoId, String evento, String detalhe) {
        this.chamadoId = chamadoId;
        this.evento = evento;
        this.detalhe = detalhe;
        this.dataHora = LocalDateTime.now();
    }
}

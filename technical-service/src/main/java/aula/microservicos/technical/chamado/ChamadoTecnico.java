package aula.microservicos.technical.chamado;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Definicao do chamado tecnico conforme o enunciado.
// id, nomeCliente e descricao vem da mensagem da fila; o restante e
// preenchido depois pela equipe tecnica (PUT /api/chamados/tecnico/{id}).
@Schema(name = "ChamadoTecnico", description = "Chamado tecnico")
@Entity
@Table(name = "TAB_CHAMADO_TECNICO")
public class ChamadoTecnico {

    @Schema(description = "Identificador unico do chamado (mensagem criada na fila)", example = "1")
    @Id
    public Long id;

    @Schema(description = "Nome do solicitante (mensagem criada na fila)", example = "Maria Souza")
    public String nomeCliente;

    @Schema(description = "Descricao do problema (mensagem criada na fila)", example = "Internet caindo varias vezes ao dia")
    @Column(length = 2000)
    public String descricao;

    @Schema(description = "FIBRA, RADIO ou CABO", example = "FIBRA")
    @Enumerated(EnumType.STRING)
    public TipoConexao tipoConexao;

    @Schema(description = "Velocidade contratada em Mbps", example = "500")
    public Integer velocidadeContratada;

    @Schema(description = "Velocidade percebida pelo cliente (Mbps)", example = "50")
    public Integer velocidadeInformada;

    @Schema(description = "Cliente informa se possui sinal", example = "true")
    public Boolean possuiSinal;

    @Schema(description = "Endereco de instalacao", example = "Rua Guaipa, 678 - Sao Paulo/SP")
    public String enderecoInstalacao;

    @Schema(description = "Indica necessidade de visita tecnica", example = "true")
    public Boolean necessitaVisita;
}

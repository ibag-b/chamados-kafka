package aula.microservicos.technical.chamado;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;

// Corpo de PUT /api/chamados/tecnico/{id}
// Somente os campos preenchidos pela equipe tecnica; id, nomeCliente e
// descricao vieram da fila e nao sao alterados aqui.
// Campos nao enviados (null) mantem o valor atual.
@Schema(name = "AtualizacaoTecnicaRequest", description = "Dados tecnicos preenchidos pela equipe")
public class AtualizacaoTecnicaRequest {

    @Schema(description = "FIBRA, RADIO ou CABO", example = "FIBRA")
    public TipoConexao tipoConexao;

    @Schema(description = "Velocidade contratada em Mbps", example = "500")
    @PositiveOrZero(message = "velocidadeContratada nao pode ser negativa")
    public Integer velocidadeContratada;

    @Schema(description = "Velocidade percebida pelo cliente (Mbps)", example = "50")
    @PositiveOrZero(message = "velocidadeInformada nao pode ser negativa")
    public Integer velocidadeInformada;

    @Schema(description = "Cliente informa se possui sinal", example = "true")
    public Boolean possuiSinal;

    @Schema(description = "Endereco de instalacao", example = "Rua Guaipa, 678 - Sao Paulo/SP")
    public String enderecoInstalacao;

    @Schema(description = "Indica necessidade de visita tecnica", example = "true")
    public Boolean necessitaVisita;
}

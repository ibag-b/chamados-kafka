package aula.microservicos.financial.chamado;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;

// Corpo de PUT /api/chamados/financeiro/{id}
// Somente os dados da fatura; id, nomeCliente e descricao vieram da fila.
// Campos nao enviados (null) mantem o valor atual.
@Schema(name = "AtualizacaoFinanceiraRequest", description = "Dados da fatura preenchidos pelo setor financeiro")
public class AtualizacaoFinanceiraRequest {

    @Schema(description = "Identificacao da fatura", example = "FAT-2026-11-000123")
    public String numeroFatura;

    @Schema(description = "Valor da fatura", example = "129.90")
    @PositiveOrZero(message = "valorFatura nao pode ser negativo")
    public BigDecimal valorFatura;

    @Schema(description = "Data de vencimento (aaaa-mm-dd)", example = "2026-11-10")
    public LocalDate dataVencimento;

    @Schema(description = "Data em que foi paga (aaaa-mm-dd)", example = "2026-11-09")
    public LocalDate dataPagamento;

    @Schema(description = "PIX, BOLETO ou CARTAO", example = "PIX")
    public FormaPagamento formaPagamento;
}

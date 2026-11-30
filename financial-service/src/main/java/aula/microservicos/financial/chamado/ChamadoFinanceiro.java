package aula.microservicos.financial.chamado;

import java.math.BigDecimal;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Definicao do chamado financeiro conforme o enunciado.
// id, nomeCliente e descricao vem da mensagem da fila; os dados da fatura
// sao preenchidos depois (PUT /api/chamados/financeiro/{id}).
@Schema(name = "ChamadoFinanceiro", description = "Chamado financeiro")
@Entity
@Table(name = "TAB_CHAMADO_FINANCEIRO")
public class ChamadoFinanceiro {

    @Schema(description = "Identificador unico do chamado (mensagem criada na fila)", example = "2")
    @Id
    public Long id;

    @Schema(description = "Nome do solicitante (mensagem criada na fila)", example = "Joao Lima")
    public String nomeCliente;

    @Schema(description = "Descricao do problema (mensagem criada na fila)", example = "Pagamento por PIX nao reconhecido")
    @Column(length = 2000)
    public String descricao;

    @Schema(description = "Identificacao da fatura", example = "FAT-2026-11-000123")
    public String numeroFatura;

    @Schema(description = "Valor da fatura", example = "129.90")
    @Column(precision = 12, scale = 2)
    public BigDecimal valorFatura;

    @Schema(description = "Data de vencimento", example = "2026-11-10")
    public LocalDate dataVencimento;

    @Schema(description = "Data em que foi paga", example = "2026-11-09")
    public LocalDate dataPagamento;

    @Schema(description = "PIX, BOLETO ou CARTAO", example = "PIX")
    @Enumerated(EnumType.STRING)
    public FormaPagamento formaPagamento;
}

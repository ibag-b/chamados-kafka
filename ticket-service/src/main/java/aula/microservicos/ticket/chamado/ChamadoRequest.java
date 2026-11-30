package aula.microservicos.ticket.chamado;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Corpo de POST /api/chamados
// id, status e dataAbertura sao definidos pelo proprio servico
@Schema(name = "ChamadoRequest", description = "Dados para abrir um chamado")
public class ChamadoRequest {

    @Schema(description = "Nome do solicitante", example = "Maria Souza", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "nomeCliente e obrigatorio")
    public String nomeCliente;

    @Schema(description = "E-mail de contato", example = "maria@email.com", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "email e obrigatorio")
    @Email(message = "email invalido")
    public String email;

    @Schema(description = "Telefone de contato", example = "(11) 99999-0000", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "telefone e obrigatorio")
    public String telefone;

    @Schema(description = "TECNICO ou FINANCEIRO", example = "TECNICO", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "categoria e obrigatoria (TECNICO ou FINANCEIRO)")
    public Categoria categoria;

    @Schema(description = "Descricao do problema", example = "Internet caindo varias vezes ao dia", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "descricao e obrigatoria")
    public String descricao;
}

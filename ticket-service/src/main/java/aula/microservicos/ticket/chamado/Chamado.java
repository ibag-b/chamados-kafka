package aula.microservicos.ticket.chamado;

import java.time.LocalDateTime;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Definicao do chamado conforme o enunciado
@Schema(name = "Chamado", description = "Chamado aberto pelo cliente")
@Entity
@Table(name = "TAB_CHAMADO")
public class Chamado {

    @Schema(description = "Identificador unico do chamado", example = "1")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Schema(description = "Nome do solicitante", example = "Maria Souza")
    @Column(nullable = false)
    public String nomeCliente;

    @Schema(description = "E-mail de contato", example = "maria@email.com")
    public String email;

    @Schema(description = "Telefone de contato", example = "(11) 99999-0000")
    public String telefone;

    @Schema(description = "TECNICO ou FINANCEIRO", example = "TECNICO")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public Categoria categoria;

    @Schema(description = "Descricao do problema", example = "Internet caindo varias vezes ao dia")
    @Column(length = 2000)
    public String descricao;

    @Schema(description = "ABERTO ou FECHADO", example = "ABERTO")
    @Enumerated(EnumType.STRING)
    public StatusChamado status;

    @Schema(description = "Data de abertura", example = "2026-11-30T19:30:00")
    public LocalDateTime dataAbertura;
}

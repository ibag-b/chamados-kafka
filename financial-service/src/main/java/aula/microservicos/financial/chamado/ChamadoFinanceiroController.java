package aula.microservicos.financial.chamado;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;

// Endpoints do enunciado:
//   PUT /api/chamados/financeiro/{id} - Atualizar os dados do chamado
//   GET /api/chamados/financeiro/{id} - Consultar chamado financeiro
//   GET /api/chamados/financeiro      - Listar chamados financeiros
@RestController
@RequestMapping("/api/chamados/financeiro")
public class ChamadoFinanceiroController {

    private final ChamadoFinanceiroRepository repo;

    public ChamadoFinanceiroController(ChamadoFinanceiroRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Atualizar os dados do chamado", tags = "chamados financeiros",
            description = "Preenche os dados da fatura. Campos nao enviados mantem o valor atual")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chamado atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Chamado financeiro nao encontrado", content = @Content) })
    @PutMapping("/{id}")
    public ResponseEntity<ChamadoFinanceiro> atualizar(
            @Parameter(description = "Id do chamado", example = "2") @PathVariable Long id,
            @Valid @RequestBody AtualizacaoFinanceiraRequest dados) {

        ChamadoFinanceiro chamado = repo.findById(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));

        if (dados.numeroFatura != null) chamado.numeroFatura = dados.numeroFatura;
        if (dados.valorFatura != null) chamado.valorFatura = dados.valorFatura;
        if (dados.dataVencimento != null) chamado.dataVencimento = dados.dataVencimento;
        if (dados.dataPagamento != null) chamado.dataPagamento = dados.dataPagamento;
        if (dados.formaPagamento != null) chamado.formaPagamento = dados.formaPagamento;

        return ResponseEntity.ok(repo.save(chamado));
    }

    @Operation(summary = "Consultar chamado financeiro", tags = "chamados financeiros")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chamado financeiro encontrado"),
            @ApiResponse(responseCode = "404", description = "Chamado financeiro nao encontrado", content = @Content) })
    @GetMapping("/{id}")
    public ResponseEntity<ChamadoFinanceiro> consultar(@Parameter(description = "Id do chamado", example = "2") @PathVariable Long id) {
        return ResponseEntity.ok(repo.findById(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id)));
    }

    @Operation(summary = "Listar chamados financeiros", tags = "chamados financeiros")
    @GetMapping
    public ResponseEntity<Iterable<ChamadoFinanceiro>> listar() {
        return ResponseEntity.ok(repo.findAll());
    }
}

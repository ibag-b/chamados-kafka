package aula.microservicos.technical.chamado;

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
//   PUT /api/chamados/tecnico/{id} - Atualizar os dados do chamado
//   GET /api/chamados/tecnico/{id} - Consultar chamado tecnico
//   GET /api/chamados/tecnico      - Listar chamados tecnicos
@RestController
@RequestMapping("/api/chamados/tecnico")
public class ChamadoTecnicoController {

    private final ChamadoTecnicoRepository repo;

    public ChamadoTecnicoController(ChamadoTecnicoRepository repo) {
        this.repo = repo;
    }

    @Operation(summary = "Atualizar os dados do chamado", tags = "chamados tecnicos",
            description = "Preenche os dados tecnicos. Campos nao enviados mantem o valor atual")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chamado atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Chamado tecnico nao encontrado", content = @Content) })
    @PutMapping("/{id}")
    public ResponseEntity<ChamadoTecnico> atualizar(
            @Parameter(description = "Id do chamado", example = "1") @PathVariable Long id,
            @Valid @RequestBody AtualizacaoTecnicaRequest dados) {

        ChamadoTecnico chamado = repo.findById(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id));

        if (dados.tipoConexao != null) chamado.tipoConexao = dados.tipoConexao;
        if (dados.velocidadeContratada != null) chamado.velocidadeContratada = dados.velocidadeContratada;
        if (dados.velocidadeInformada != null) chamado.velocidadeInformada = dados.velocidadeInformada;
        if (dados.possuiSinal != null) chamado.possuiSinal = dados.possuiSinal;
        if (dados.enderecoInstalacao != null) chamado.enderecoInstalacao = dados.enderecoInstalacao;
        if (dados.necessitaVisita != null) chamado.necessitaVisita = dados.necessitaVisita;

        return ResponseEntity.ok(repo.save(chamado));
    }

    @Operation(summary = "Consultar chamado tecnico", tags = "chamados tecnicos")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chamado tecnico encontrado"),
            @ApiResponse(responseCode = "404", description = "Chamado tecnico nao encontrado", content = @Content) })
    @GetMapping("/{id}")
    public ResponseEntity<ChamadoTecnico> consultar(@Parameter(description = "Id do chamado", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(repo.findById(id).orElseThrow(() -> new ChamadoNaoEncontradoException(id)));
    }

    @Operation(summary = "Listar chamados tecnicos", tags = "chamados tecnicos")
    @GetMapping
    public ResponseEntity<Iterable<ChamadoTecnico>> listar() {
        return ResponseEntity.ok(repo.findAll());
    }
}

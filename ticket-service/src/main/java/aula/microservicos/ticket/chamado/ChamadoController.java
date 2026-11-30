package aula.microservicos.ticket.chamado;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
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
//   POST /api/chamados                 - Abrir chamado
//   GET  /api/chamados/{id}            - Consultar chamado
//   GET  /api/chamados                 - Listar chamados
//   GET  /api/chamados/{id}/historico  - Consultar historico
// Extra:
//   PUT  /api/chamados/{id}/fechar     - Fechar chamado (status FECHADO)
@RestController
@RequestMapping("/api/chamados")
public class ChamadoController {

    private final ChamadoService service;

    public ChamadoController(ChamadoService service) {
        this.service = service;
    }

    @Operation(summary = "Abrir chamado", tags = "chamados",
            description = "Registra o chamado e encaminha para a fila chamado-tecnico ou chamado-financeiro conforme a categoria")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Chamado aberto"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos", content = @Content) })
    @PostMapping
    public ResponseEntity<Chamado> abrir(@Valid @RequestBody ChamadoRequest dados) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.abrir(dados));
    }

    @Operation(summary = "Consultar chamado", tags = "chamados")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chamado encontrado"),
            @ApiResponse(responseCode = "404", description = "Chamado nao encontrado", content = @Content) })
    @GetMapping("/{id}")
    public ResponseEntity<Chamado> consultar(@Parameter(description = "Id do chamado", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.consultar(id));
    }

    @Operation(summary = "Listar chamados", tags = "chamados")
    @GetMapping
    public ResponseEntity<Iterable<Chamado>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @Operation(summary = "Consultar historico", tags = "chamados",
            description = "Eventos do chamado em ordem cronologica: ABERTO, ENCAMINHADO (ou FALHA_ENCAMINHAMENTO) e FECHADO")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historico do chamado"),
            @ApiResponse(responseCode = "404", description = "Chamado nao encontrado", content = @Content) })
    @GetMapping("/{id}/historico")
    public ResponseEntity<List<HistoricoChamado>> historico(@Parameter(description = "Id do chamado", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.historico(id));
    }

    @Operation(summary = "Fechar chamado (extra)", tags = "chamados",
            description = "Altera o status para FECHADO e registra no historico")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Chamado fechado"),
            @ApiResponse(responseCode = "404", description = "Chamado nao encontrado", content = @Content) })
    @PutMapping("/{id}/fechar")
    public ResponseEntity<Chamado> fechar(@Parameter(description = "Id do chamado", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok(service.fechar(id));
    }
}

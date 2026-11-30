package aula.microservicos.financial.chamado;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Chamado financeiro inexistente -> HTTP 404
@ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Chamado financeiro nao encontrado")
public class ChamadoNaoEncontradoException extends RuntimeException {

    public ChamadoNaoEncontradoException(Long id) {
        super("Chamado financeiro nao encontrado: " + id);
    }
}

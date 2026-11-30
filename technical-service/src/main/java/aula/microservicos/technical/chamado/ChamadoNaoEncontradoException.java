package aula.microservicos.technical.chamado;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Chamado tecnico inexistente -> HTTP 404
@ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Chamado tecnico nao encontrado")
public class ChamadoNaoEncontradoException extends RuntimeException {

    public ChamadoNaoEncontradoException(Long id) {
        super("Chamado tecnico nao encontrado: " + id);
    }
}

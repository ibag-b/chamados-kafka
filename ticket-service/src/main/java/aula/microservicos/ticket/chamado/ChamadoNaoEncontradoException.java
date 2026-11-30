package aula.microservicos.ticket.chamado;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

// Chamado inexistente -> HTTP 404
@ResponseStatus(value = HttpStatus.NOT_FOUND, reason = "Chamado nao encontrado")
public class ChamadoNaoEncontradoException extends RuntimeException {

    public ChamadoNaoEncontradoException(Long id) {
        super("Chamado nao encontrado: " + id);
    }
}

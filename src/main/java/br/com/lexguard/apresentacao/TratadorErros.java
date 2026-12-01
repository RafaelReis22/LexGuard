package br.com.lexguard.apresentacao;

import br.com.lexguard.aplicacao.AcessoNegadoException;
import br.com.lexguard.aplicacao.RecursoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.Map;

/** Respostas de erro no formato {"mensagem": "..."}, que o front mostra direto na tela. */
@RestControllerAdvice
public class TratadorErros {

    @ExceptionHandler(AcessoNegadoException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Map<String, String> acessoNegado(AcessoNegadoException e) {
        return Map.of("mensagem", e.getMessage());
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, String> naoEncontrado(RecursoNaoEncontradoException e) {
        return Map.of("mensagem", e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalido(MethodArgumentNotValidException e) {
        String mensagem = e.getBindingResult().getFieldErrors().stream()
                .map(erro -> erro.getDefaultMessage())
                .findFirst()
                .orElse("Dados inválidos.");
        return Map.of("mensagem", mensagem);
    }

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentTypeMismatchException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> requisicaoRuim(Exception e) {
        String mensagem = e instanceof MethodArgumentTypeMismatchException
                ? "Parâmetro inválido: " + ((MethodArgumentTypeMismatchException) e).getName()
                : e.getMessage();
        return Map.of("mensagem", mensagem);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public Map<String, String> arquivoGrande(MaxUploadSizeExceededException e) {
        return Map.of("mensagem", "O arquivo passa do limite de 20 MB.");
    }
}

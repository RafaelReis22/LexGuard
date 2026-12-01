package br.com.lexguard.aplicacao;

/** O documento (ou o arquivo dele) não existe. */
public class RecursoNaoEncontradoException extends RuntimeException {

    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}

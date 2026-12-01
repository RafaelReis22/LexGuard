package br.com.lexguard.aplicacao;

/** O OPA negou a ação (ou não respondeu: o sistema é fail-closed). */
public class AcessoNegadoException extends RuntimeException {

    public AcessoNegadoException(String mensagem) {
        super(mensagem);
    }
}

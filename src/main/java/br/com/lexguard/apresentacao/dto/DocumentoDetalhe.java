package br.com.lexguard.apresentacao.dto;

import br.com.lexguard.aplicacao.ServicoDocumento.Permissoes;
import br.com.lexguard.dominio.modelo.Departamento;
import br.com.lexguard.dominio.modelo.Documento;
import br.com.lexguard.dominio.modelo.StatusDocumento;

import java.time.LocalDateTime;
import java.util.UUID;

/** Documento aberto, com o que o usuário atual pode fazer com ele. */
public record DocumentoDetalhe(
        UUID id,
        String titulo,
        String conteudo,
        StatusDocumento status,
        Departamento departamento,
        String cliente,
        String numeroProcesso,
        String donoAtualNome,
        String atualizadoPorNome,
        LocalDateTime criadoEm,
        LocalDateTime atualizadoEm,
        String arquivoNome,
        Permissoes permissoes) {

    public static DocumentoDetalhe de(Documento d, Permissoes permissoes) {
        return new DocumentoDetalhe(d.getId(), d.getTitulo(), d.getConteudo(), d.getStatus(),
                d.getDepartamento(), d.getCliente(), d.getNumeroProcesso(), d.getDonoAtualNome(),
                d.getAtualizadoPorNome(), d.getCriadoEm(), d.getAtualizadoEm(), d.getArquivoNome(), permissoes);
    }
}

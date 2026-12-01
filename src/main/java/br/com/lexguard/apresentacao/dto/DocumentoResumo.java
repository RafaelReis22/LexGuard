package br.com.lexguard.apresentacao.dto;

import br.com.lexguard.dominio.modelo.Departamento;
import br.com.lexguard.dominio.modelo.Documento;
import br.com.lexguard.dominio.modelo.StatusDocumento;

import java.time.LocalDateTime;
import java.util.UUID;

/** Linha da listagem: sem o conteúdo, que pode ser grande. */
public record DocumentoResumo(
        UUID id,
        String titulo,
        StatusDocumento status,
        Departamento departamento,
        String cliente,
        String numeroProcesso,
        String donoAtualNome,
        String atualizadoPorNome,
        LocalDateTime atualizadoEm,
        boolean temArquivo) {

    public static DocumentoResumo de(Documento d) {
        return new DocumentoResumo(d.getId(), d.getTitulo(), d.getStatus(), d.getDepartamento(),
                d.getCliente(), d.getNumeroProcesso(), d.getDonoAtualNome(), d.getAtualizadoPorNome(),
                d.getAtualizadoEm(), d.getArquivoChave() != null);
    }
}

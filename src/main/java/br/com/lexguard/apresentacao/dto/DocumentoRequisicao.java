package br.com.lexguard.apresentacao.dto;

import br.com.lexguard.aplicacao.ServicoDocumento.DadosDocumento;
import br.com.lexguard.dominio.modelo.Departamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Corpo de criação e de edição de um documento. */
public record DocumentoRequisicao(
        @NotBlank(message = "Informe o título.") @Size(max = 200, message = "O título aceita até 200 caracteres.") String titulo,
        @Size(max = 200_000, message = "O conteúdo aceita até 200 mil caracteres.") String conteudo,
        @NotNull(message = "Escolha a área do documento.") Departamento departamento,
        @Size(max = 200, message = "O nome do cliente aceita até 200 caracteres.") String cliente,
        @Size(max = 40, message = "O número do processo aceita até 40 caracteres.") String numeroProcesso) {

    public DadosDocumento paraDados() {
        return new DadosDocumento(titulo, conteudo, departamento, cliente, numeroProcesso);
    }
}

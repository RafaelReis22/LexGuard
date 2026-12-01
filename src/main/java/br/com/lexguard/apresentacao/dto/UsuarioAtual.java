package br.com.lexguard.apresentacao.dto;

/** Quem está logado e se pode abrir documentos novos na própria área. */
public record UsuarioAtual(String id, String nome, String papel, String departamento, boolean podeCriar) {
}

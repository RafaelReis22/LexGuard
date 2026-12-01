package br.com.lexguard.dominio.modelo;

/**
 * Quem está fazendo a requisição, já extraído do token do Auth0.
 * O papel e o departamento são os atributos que as regras do OPA avaliam.
 */
public record Usuario(String id, String nome, String papel, String departamento) {
}

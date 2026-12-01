package br.com.lexguard.apresentacao;

import br.com.lexguard.dominio.modelo.Usuario;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Map;

/**
 * Lê o usuário a partir do JWT do Auth0. Papel e departamento chegam como claims
 * customizadas (configuradas numa Action do Auth0); sem elas valem os padrões abaixo.
 */
final class UsuarioAutenticado {

    static final String CLAIM_PAPEL = "https://lexguard.com/role";
    static final String CLAIM_DEPARTAMENTO = "https://lexguard.com/department";
    static final String CLAIM_NOME = "https://lexguard.com/name";

    private static final String PAPEL_PADRAO = "SENIOR_LAWYER";
    private static final String DEPARTAMENTO_PADRAO = "TRABALHISTA";

    private UsuarioAutenticado() {
    }

    static Usuario de(JwtAuthenticationToken token) {
        Map<String, Object> claims = token.getTokenAttributes();
        String nome = texto(claims, CLAIM_NOME, texto(claims, "name", token.getName()));
        return new Usuario(
                token.getName(),
                nome,
                texto(claims, CLAIM_PAPEL, PAPEL_PADRAO),
                texto(claims, CLAIM_DEPARTAMENTO, DEPARTAMENTO_PADRAO));
    }

    private static String texto(Map<String, Object> claims, String chave, String padrao) {
        Object valor = claims.get(chave);
        return valor == null || valor.toString().isBlank() ? padrao : valor.toString();
    }
}

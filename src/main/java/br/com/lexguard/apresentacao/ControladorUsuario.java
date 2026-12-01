package br.com.lexguard.apresentacao;

import br.com.lexguard.aplicacao.ServicoDocumento;
import br.com.lexguard.apresentacao.dto.UsuarioAtual;
import br.com.lexguard.dominio.modelo.Usuario;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ControladorUsuario {

    private final ServicoDocumento servico;

    /** Usado pelo front para saber papel, área e se mostra o botão de nova peça. */
    @GetMapping("/api/me")
    public UsuarioAtual eu(JwtAuthenticationToken token) {
        Usuario usuario = UsuarioAutenticado.de(token);
        return new UsuarioAtual(usuario.id(), usuario.nome(), usuario.papel(), usuario.departamento(),
                servico.podeCriar(usuario));
    }
}

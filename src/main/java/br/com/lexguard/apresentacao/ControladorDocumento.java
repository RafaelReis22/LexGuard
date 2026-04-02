package br.com.lexguard.apresentacao;

import br.com.lexguard.dominio.modelo.Departamento;
import br.com.lexguard.dominio.modelo.Documento;
import br.com.lexguard.dominio.modelo.StatusDocumento;
import br.com.lexguard.infraestrutura.InjetorOpaHttp;
import br.com.lexguard.infraestrutura.OpaPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/documentos")
@RequiredArgsConstructor
public class ControladorDocumento {

    private final InjetorOpaHttp opaHttp;

    @PostMapping("/{id}/publicar")
    public ResponseEntity<String> publicarDocumento(@PathVariable String id, JwtAuthenticationToken token) {
        
        // Simulação de busca no banco de dados (Em um projeto total, usaria Injeção do Repository)
        // Vamos fingir que o documento solicitado é Trabalhista e está como Rascunho
        Documento documentoMockBanco = Documento.builder()
                .id(UUID.fromString(id))
                .departamento(Departamento.TRABALHISTA)
                .status(StatusDocumento.RASCUNHO)
                .build();

        // 1. Extração da Identidade (Auth0)
        // No mundo real, preparamos as "Actions/Rules" no painel do Auth0 para embutir variáveis
        String role = token.getTokenAttributes().getOrDefault("https://lexguard.com/role", "SENIOR_LAWYER").toString();
        String depto = token.getTokenAttributes().getOrDefault("https://lexguard.com/department", "TRABALHISTA").toString();

        OpaPayload.OpaUser opaUser = OpaPayload.OpaUser.builder()
                .id(token.getName())
                .role(role)
                .department(depto)
                .build();

        // 2. Juiz de Autorização (OPA)
        boolean autorizado = opaHttp.isAutorizado("PUBLISH", opaUser, documentoMockBanco);

        // 3. Sentença
        if (!autorizado) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body("Acesso Negado pelo OPA! Politica de segurança ABAC violada.");
        }

        return ResponseEntity.ok("Sucesso! Documento publicado garantido pelo Motor OPA.");
    }
}

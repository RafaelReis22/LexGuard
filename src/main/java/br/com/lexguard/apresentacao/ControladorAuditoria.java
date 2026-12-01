package br.com.lexguard.apresentacao;

import br.com.lexguard.aplicacao.ServicoDocumento;
import br.com.lexguard.dominio.modelo.Documento;
import br.com.lexguard.infraestrutura.RepositorioDocumento;
import org.springframework.data.history.Revision;
import org.springframework.data.history.Revisions;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auditoria")
public class ControladorAuditoria {

    private final RepositorioDocumento repositorioDocumento;
    private final ServicoDocumento servicoDocumento;

    public ControladorAuditoria(RepositorioDocumento repositorioDocumento, ServicoDocumento servicoDocumento) {
        this.repositorioDocumento = repositorioDocumento;
        this.servicoDocumento = servicoDocumento;
    }

    /**
     * Puxa o histórico "Fantasma" imutável (Máquina do tempo) de qualquer documento.
     * Serve para o Sócio Investigador olhar todas as linhas do tempo de um contrato caso ele desconfie de falhas.
     */
    @GetMapping("/documentos/{id}/historico")
    public ResponseEntity<List<Documento>> resgatarHistoricoDeDocumento(@PathVariable UUID id, JwtAuthenticationToken token) {
        // Só quem pode ler o documento hoje (regra READ do OPA) vê as versões passadas dele
        servicoDocumento.buscar(UsuarioAutenticado.de(token), id);

        // Comunica com a tabela paralela "documentos_aud" invisível usando o superpoder do Repository
        Revisions<Integer, Documento> revisoes = repositorioDocumento.findRevisions(id);

        if (revisoes.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Converte as Revisions complexas em uma List crua para jogar na tela do Advogado Sócio
        List<Documento> fotografiasPassadas = revisoes.stream()
                .map(Revision::getEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(fotografiasPassadas);
    }
}

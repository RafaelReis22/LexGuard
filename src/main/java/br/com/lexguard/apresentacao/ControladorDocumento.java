package br.com.lexguard.apresentacao;

import br.com.lexguard.aplicacao.ServicoDocumento;
import br.com.lexguard.aplicacao.ServicoDocumento.LinkTemporario;
import br.com.lexguard.aplicacao.ServicoDocumento.Versao;
import br.com.lexguard.apresentacao.dto.DocumentoDetalhe;
import br.com.lexguard.apresentacao.dto.DocumentoRequisicao;
import br.com.lexguard.apresentacao.dto.DocumentoResumo;
import br.com.lexguard.dominio.modelo.Documento;
import br.com.lexguard.dominio.modelo.StatusDocumento;
import br.com.lexguard.dominio.modelo.Usuario;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documentos")
@RequiredArgsConstructor
public class ControladorDocumento {

    private final ServicoDocumento servico;

    @GetMapping
    public List<DocumentoResumo> listar(@RequestParam(required = false) StatusDocumento status,
                                        @RequestParam(required = false) String cliente,
                                        @RequestParam(required = false, name = "q") String busca,
                                        JwtAuthenticationToken token) {
        return servico.listar(UsuarioAutenticado.de(token), status, cliente, busca).stream()
                .map(DocumentoResumo::de)
                .toList();
    }

    @GetMapping("/{id}")
    public DocumentoDetalhe abrir(@PathVariable UUID id, JwtAuthenticationToken token) {
        Usuario usuario = UsuarioAutenticado.de(token);
        return detalhe(usuario, servico.buscar(usuario, id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoDetalhe criar(@Valid @RequestBody DocumentoRequisicao requisicao, JwtAuthenticationToken token) {
        Usuario usuario = UsuarioAutenticado.de(token);
        return detalhe(usuario, servico.criar(usuario, requisicao.paraDados()));
    }

    @PutMapping("/{id}")
    public DocumentoDetalhe atualizar(@PathVariable UUID id, @Valid @RequestBody DocumentoRequisicao requisicao,
                                      JwtAuthenticationToken token) {
        Usuario usuario = UsuarioAutenticado.de(token);
        return detalhe(usuario, servico.atualizar(usuario, id, requisicao.paraDados()));
    }

    @PostMapping("/{id}/publicar")
    public DocumentoDetalhe publicar(@PathVariable UUID id, JwtAuthenticationToken token) {
        Usuario usuario = UsuarioAutenticado.de(token);
        return detalhe(usuario, servico.publicar(usuario, id));
    }

    @GetMapping("/{id}/versoes")
    public List<Versao> versoes(@PathVariable UUID id, JwtAuthenticationToken token) {
        return servico.versoes(UsuarioAutenticado.de(token), id);
    }

    @PostMapping(path = "/{id}/arquivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentoDetalhe enviarArquivo(@PathVariable UUID id, @RequestParam("arquivo") MultipartFile arquivo,
                                          JwtAuthenticationToken token) throws IOException {
        if (arquivo.isEmpty()) {
            throw new IllegalArgumentException("Escolha um arquivo para enviar.");
        }
        Usuario usuario = UsuarioAutenticado.de(token);
        Documento documento = servico.anexarArquivo(usuario, id, arquivo.getOriginalFilename(),
                arquivo.getContentType(), arquivo.getBytes());
        return detalhe(usuario, documento);
    }

    @GetMapping("/{id}/download")
    public LinkTemporario download(@PathVariable UUID id, JwtAuthenticationToken token) {
        return servico.linkDeDownload(UsuarioAutenticado.de(token), id);
    }

    private DocumentoDetalhe detalhe(Usuario usuario, Documento documento) {
        return DocumentoDetalhe.de(documento, servico.permissoes(usuario, documento));
    }
}

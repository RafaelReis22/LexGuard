package br.com.lexguard.aplicacao;

import br.com.lexguard.dominio.modelo.Departamento;
import br.com.lexguard.dominio.modelo.Documento;
import br.com.lexguard.dominio.modelo.StatusDocumento;
import br.com.lexguard.dominio.modelo.Usuario;
import br.com.lexguard.infraestrutura.InjetorOpaHttp;
import br.com.lexguard.infraestrutura.OpaPayload;
import br.com.lexguard.infraestrutura.RepositorioDocumento;
import br.com.lexguard.infraestrutura.ServicoArmazenamentoS3;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.history.Revision;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Casos de uso dos documentos. Toda ação passa pelo OPA antes de tocar no banco ou no cofre:
 * as regras de quem pode o quê vivem só em opa/regras.rego.
 */
@Service
@RequiredArgsConstructor
public class ServicoDocumento {

    static final String LER = "READ";
    static final String CRIAR = "CREATE";
    static final String EDITAR = "UPDATE";
    static final String PUBLICAR = "PUBLISH";

    private final RepositorioDocumento repositorio;
    private final InjetorOpaHttp opa;
    private final ServicoArmazenamentoS3 cofre;

    public record DadosDocumento(String titulo, String conteudo, Departamento departamento,
                                 String cliente, String numeroProcesso) {
    }

    public record Permissoes(boolean ler, boolean editar, boolean publicar) {
    }

    public record Versao(int numero, Instant data, String titulo, StatusDocumento status, String autor) {
    }

    public record LinkTemporario(String url, String nomeArquivo, Instant expiraEm) {
    }

    /** Documentos que o usuário pode ler, do mais recente para o mais antigo. */
    @Transactional(readOnly = true)
    public List<Documento> listar(Usuario usuario, StatusDocumento status, String cliente, String busca) {
        String termo = normalizar(busca);
        return repositorio.findAll(Sort.by(Sort.Direction.DESC, "atualizadoEm")).stream()
                .filter(d -> status == null || d.getStatus() == status)
                .filter(d -> cliente == null || cliente.isBlank() || cliente.equalsIgnoreCase(d.getCliente()))
                .filter(d -> termo == null || contem(d, termo))
                .filter(d -> autorizado(LER, usuario, d))
                .toList();
    }

    @Transactional(readOnly = true)
    public Documento buscar(Usuario usuario, UUID id) {
        Documento documento = carregar(id);
        exigir(LER, usuario, documento);
        return documento;
    }

    public Permissoes permissoes(Usuario usuario, Documento documento) {
        return new Permissoes(
                autorizado(LER, usuario, documento),
                autorizado(EDITAR, usuario, documento),
                autorizado(PUBLICAR, usuario, documento));
    }

    /** Pergunta ao OPA se o usuário pode abrir um rascunho na própria área. */
    public boolean podeCriar(Usuario usuario) {
        Documento rascunho = Documento.builder()
                .status(StatusDocumento.RASCUNHO)
                .departamento(departamentoDe(usuario))
                .donoAtualId(usuario.id())
                .build();
        return autorizado(CRIAR, usuario, rascunho);
    }

    @Transactional
    public Documento criar(Usuario usuario, DadosDocumento dados) {
        Documento documento = Documento.builder()
                .status(StatusDocumento.RASCUNHO)
                .donoAtualId(usuario.id())
                .donoAtualNome(usuario.nome())
                .build();
        aplicar(documento, dados, usuario);
        exigir(CRIAR, usuario, documento);
        return repositorio.save(documento);
    }

    @Transactional
    public Documento atualizar(Usuario usuario, UUID id, DadosDocumento dados) {
        Documento documento = carregar(id);
        exigir(EDITAR, usuario, documento);
        aplicar(documento, dados, usuario);
        return repositorio.save(documento);
    }

    @Transactional
    public Documento publicar(Usuario usuario, UUID id) {
        Documento documento = carregar(id);
        exigir(PUBLICAR, usuario, documento);
        documento.setStatus(StatusDocumento.PUBLICADO);
        documento.setAtualizadoPorNome(usuario.nome());
        return repositorio.save(documento);
    }

    /** Versões guardadas pelo Envers, da mais nova para a mais antiga. */
    @Transactional(readOnly = true)
    public List<Versao> versoes(Usuario usuario, UUID id) {
        buscar(usuario, id);
        return repositorio.findRevisions(id).stream()
                .map(ServicoDocumento::paraVersao)
                .sorted(Comparator.comparingInt(Versao::numero).reversed())
                .toList();
    }

    @Transactional
    public Documento anexarArquivo(Usuario usuario, UUID id, String nomeOriginal, String contentType, byte[] conteudo) {
        Documento documento = carregar(id);
        exigir(EDITAR, usuario, documento);
        String nome = nomeSeguro(nomeOriginal);
        String chave = id + "/" + UUID.randomUUID() + "-" + nome;
        cofre.enviar(chave, conteudo, contentType);
        documento.setArquivoChave(chave);
        documento.setArquivoNome(nome);
        documento.setAtualizadoPorNome(usuario.nome());
        return repositorio.save(documento);
    }

    @Transactional(readOnly = true)
    public LinkTemporario linkDeDownload(Usuario usuario, UUID id) {
        Documento documento = buscar(usuario, id);
        if (documento.getArquivoChave() == null) {
            throw new RecursoNaoEncontradoException("Este documento ainda não tem arquivo no cofre.");
        }
        String url = cofre.gerarLinkTemporario(documento.getArquivoChave());
        return new LinkTemporario(url, documento.getArquivoNome(),
                Instant.now().plus(ServicoArmazenamentoS3.VALIDADE_DO_LINK));
    }

    private Documento carregar(UUID id) {
        return repositorio.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Documento não encontrado."));
    }

    private void exigir(String acao, Usuario usuario, Documento documento) {
        if (!autorizado(acao, usuario, documento)) {
            throw new AcessoNegadoException("Acesso Negado pelo OPA! Politica de segurança ABAC violada.");
        }
    }

    private boolean autorizado(String acao, Usuario usuario, Documento documento) {
        OpaPayload.OpaUser opaUser = OpaPayload.OpaUser.builder()
                .id(usuario.id())
                .role(usuario.papel())
                .department(usuario.departamento())
                .build();
        return opa.isAutorizado(acao, opaUser, documento);
    }

    private static void aplicar(Documento documento, DadosDocumento dados, Usuario usuario) {
        documento.setTitulo(dados.titulo().trim());
        documento.setConteudo(dados.conteudo());
        documento.setDepartamento(dados.departamento());
        documento.setCliente(vazioParaNulo(dados.cliente()));
        documento.setNumeroProcesso(vazioParaNulo(dados.numeroProcesso()));
        documento.setAtualizadoPorNome(usuario.nome());
    }

    private static Versao paraVersao(Revision<Integer, Documento> revisao) {
        Documento foto = revisao.getEntity();
        return new Versao(revisao.getRequiredRevisionNumber(), revisao.getRevisionInstant().orElse(null),
                foto.getTitulo(), foto.getStatus(), foto.getAtualizadoPorNome());
    }

    private static Departamento departamentoDe(Usuario usuario) {
        try {
            return Departamento.valueOf(usuario.departamento());
        } catch (IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

    private static boolean contem(Documento d, String termo) {
        return Stream.of(d.getTitulo(), d.getCliente(), d.getNumeroProcesso(), d.getConteudo())
                .anyMatch(campo -> campo != null && campo.toLowerCase(Locale.ROOT).contains(termo));
    }

    private static String normalizar(String busca) {
        return busca == null || busca.isBlank() ? null : busca.trim().toLowerCase(Locale.ROOT);
    }

    private static String vazioParaNulo(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    /** Mantém só letras, números, ponto, hífen e sublinhado: a chave do S3 não carrega caminho vindo do cliente. */
    static String nomeSeguro(String nomeOriginal) {
        String base = nomeOriginal == null ? "" : nomeOriginal.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1).replaceAll("[^A-Za-z0-9._-]", "_");
        return base.isBlank() || base.chars().allMatch(c -> c == '.') ? "arquivo" : base;
    }
}

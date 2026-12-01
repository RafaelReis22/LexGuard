package br.com.lexguard;

import br.com.lexguard.dominio.modelo.Departamento;
import br.com.lexguard.dominio.modelo.Documento;
import br.com.lexguard.dominio.modelo.StatusDocumento;
import br.com.lexguard.infraestrutura.InjetorOpaHttp;
import br.com.lexguard.infraestrutura.OpaPayload;
import br.com.lexguard.infraestrutura.RepositorioDocumento;
import br.com.lexguard.infraestrutura.ServicoArmazenamentoS3;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Fluxos de documentos com o OPA simulado por uma cópia das regras de opa/regras.rego,
 * para testar a API sem subir o motor de políticas.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
class DocumentosIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @MockBean
    ServicoArmazenamentoS3 cofre;

    @MockBean
    InjetorOpaHttp opa;

    @Autowired
    MockMvc mockMvc;

    @Autowired
    RepositorioDocumento repositorio;

    @BeforeEach
    void preparar() {
        repositorio.deleteAll();
        when(opa.isAutorizado(anyString(), any(), any()))
                .thenAnswer(inv -> regrasDoRego(inv.getArgument(0), inv.getArgument(1), inv.getArgument(2)));
    }

    @Test
    void listarMostraSoOsDocumentosQueOUsuarioPodeLer() throws Exception {
        salvar("Recurso de Apelação", Departamento.TRABALHISTA, StatusDocumento.RASCUNHO, "auth0|lucas", "Lucas Melo");
        salvar("Parecer sobre ICMS", Departamento.TRIBUTARIO, StatusDocumento.PUBLICADO, "auth0|carla", "Carla Menezes");

        mockMvc.perform(get("/api/documentos").with(advogadaTrabalhista()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].titulo").value("Recurso de Apelação"))
                .andExpect(jsonPath("$[0].temArquivo").value(false));
    }

    @Test
    void estagiarioCriaRascunhoEFicaComoDono() throws Exception {
        mockMvc.perform(post("/api/documentos").with(estagiario())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo": "Contrarrazões", "conteudo": "Texto", "departamento": "TRABALHISTA",
                                 "cliente": "Transportes Lima S.A.", "numeroProcesso": "0020318-77.2026.5.04.0003"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("RASCUNHO"))
                .andExpect(jsonPath("$.donoAtualNome").value("Lucas Melo"))
                .andExpect(jsonPath("$.cliente").value("Transportes Lima S.A."))
                .andExpect(jsonPath("$.permissoes.editar").value(true))
                .andExpect(jsonPath("$.permissoes.publicar").value(false));
    }

    @Test
    void advogadoSeniorNaoAbreRascunhoNovo() throws Exception {
        mockMvc.perform(post("/api/documentos").with(advogadaTrabalhista())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\": \"Peça\", \"departamento\": \"TRABALHISTA\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensagem").value("Acesso Negado pelo OPA! Politica de segurança ABAC violada."));
    }

    @Test
    void tituloEmBrancoVoltaMensagemDeValidacao() throws Exception {
        mockMvc.perform(post("/api/documentos").with(estagiario())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"titulo\": \" \", \"departamento\": \"TRABALHISTA\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Informe o título."));
    }

    @Test
    void publicarMudaASituacaoEGuardaAVersaoComOAutor() throws Exception {
        Documento rascunho = salvar("Recurso de Apelação", Departamento.TRABALHISTA, StatusDocumento.RASCUNHO,
                "auth0|lucas", "Lucas Melo");

        mockMvc.perform(post("/api/documentos/" + rascunho.getId() + "/publicar").with(advogadaTrabalhista()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PUBLICADO"))
                .andExpect(jsonPath("$.atualizadoPorNome").value("Ana Ribeiro"));

        mockMvc.perform(get("/api/documentos/" + rascunho.getId() + "/versoes").with(advogadaTrabalhista()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].status").value("PUBLICADO"))
                .andExpect(jsonPath("$[0].autor").value("Ana Ribeiro"))
                .andExpect(jsonPath("$[1].autor").value("Lucas Melo"));
    }

    @Test
    void historicoDaAuditoriaExigePermissaoDeLeitura() throws Exception {
        Documento tributario = salvar("Parecer sobre ICMS", Departamento.TRIBUTARIO, StatusDocumento.PUBLICADO,
                "auth0|carla", "Carla Menezes");

        mockMvc.perform(get("/api/auditoria/documentos/" + tributario.getId() + "/historico").with(advogadaTrabalhista()))
                .andExpect(status().isForbidden());
    }

    @Test
    void arquivoVaiProCofreEODownloadSaiPorLinkTemporario() throws Exception {
        Documento rascunho = salvar("Recurso de Apelação", Departamento.TRABALHISTA, StatusDocumento.RASCUNHO,
                "auth0|lucas", "Lucas Melo");

        mockMvc.perform(get("/api/documentos/" + rascunho.getId() + "/download").with(advogadaTrabalhista()))
                .andExpect(status().isNotFound());

        MockMultipartFile pdf = new MockMultipartFile("arquivo", "recurso final.pdf", "application/pdf", new byte[]{1, 2, 3});
        mockMvc.perform(multipart("/api/documentos/" + rascunho.getId() + "/arquivo").file(pdf).with(estagiario()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.arquivoNome").value("recurso_final.pdf"));
        verify(cofre).enviar(argThat(chave -> chave.startsWith(rascunho.getId() + "/") && chave.endsWith("-recurso_final.pdf")),
                any(), eq("application/pdf"));

        when(cofre.gerarLinkTemporario(anyString())).thenReturn("http://localhost:9000/assinado");
        mockMvc.perform(get("/api/documentos/" + rascunho.getId() + "/download").with(advogadaTrabalhista()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("http://localhost:9000/assinado"))
                .andExpect(jsonPath("$.nomeArquivo", endsWith(".pdf")));
    }

    @Test
    void meInformaSeOUsuarioPodeCriar() throws Exception {
        mockMvc.perform(get("/api/me").with(estagiario()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Lucas Melo"))
                .andExpect(jsonPath("$.podeCriar").value(true));

        mockMvc.perform(get("/api/me").with(advogadaTrabalhista()))
                .andExpect(jsonPath("$.papel").value("SENIOR_LAWYER"))
                .andExpect(jsonPath("$.podeCriar").value(false));
    }

    private Documento salvar(String titulo, Departamento departamento, StatusDocumento status, String donoId, String donoNome) {
        return repositorio.save(Documento.builder()
                .titulo(titulo)
                .departamento(departamento)
                .status(status)
                .donoAtualId(donoId)
                .donoAtualNome(donoNome)
                .atualizadoPorNome(donoNome)
                .build());
    }

    private static JwtRequestPostProcessor estagiario() {
        return usuario("auth0|lucas", "Lucas Melo", "INTERN", "TRABALHISTA");
    }

    private static JwtRequestPostProcessor advogadaTrabalhista() {
        return usuario("auth0|ana", "Ana Ribeiro", "SENIOR_LAWYER", "TRABALHISTA");
    }

    private static JwtRequestPostProcessor usuario(String id, String nome, String papel, String departamento) {
        return jwt().jwt(b -> b.subject(id)
                .claim("https://lexguard.com/name", nome)
                .claim("https://lexguard.com/role", papel)
                .claim("https://lexguard.com/department", departamento));
    }

    /** Mesmas regras de opa/regras.rego. */
    private static boolean regrasDoRego(String acao, OpaPayload.OpaUser user, Documento doc) {
        boolean rascunho = doc.getStatus() == StatusDocumento.RASCUNHO;
        boolean mesmaArea = doc.getDepartamento() != null && doc.getDepartamento().name().equals(user.getDepartment());
        return switch (user.getRole()) {
            case "INTERN" -> rascunho && (acao.equals("CREATE") || acao.equals("UPDATE") || acao.equals("READ"));
            case "SENIOR_LAWYER" -> mesmaArea && (acao.equals("PUBLISH") || acao.equals("READ"));
            case "PARTNER" -> acao.equals("READ")
                    || (acao.equals("UPDATE") && rascunho && user.getId().equals(doc.getDonoAtualId()));
            default -> false;
        };
    }
}

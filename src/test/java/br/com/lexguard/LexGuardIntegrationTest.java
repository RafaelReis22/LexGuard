package br.com.lexguard;

import br.com.lexguard.dominio.modelo.Departamento;
import br.com.lexguard.dominio.modelo.Documento;
import br.com.lexguard.infraestrutura.RepositorioDocumento;
import br.com.lexguard.infraestrutura.ServicoArmazenamentoS3;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
public class LexGuardIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    // Mocked to avoid S3/MinIO connection attempts during tests
    @MockBean
    ServicoArmazenamentoS3 servicoArmazenamentoS3;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RepositorioDocumento repositorioDocumento;

    @Test
    void testeIntegracao_UsuarioSemTokenNaoDeveAtingirOBanco() throws Exception {
        // Se alguém não mandar um token Auth0, Spring Security deve bloquear com "401"
        mockMvc.perform(post("/api/documentos/" + UUID.randomUUID() + "/publicar"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testeIntegracao_OpaEmModoFailClosedBarraConexao() throws Exception {
        // Mockamos a injeção do JWT Security para simular um Advogado falso sem bater na nuvem do Auth0.
        // Como o OPA não está mockado e estamos no TestContainer, o InjetorOpaHttp dispara erro
        // de conexão local e cai no seu bloco catch (Bloqueio Total).
        Documento rascunho = repositorioDocumento.save(Documento.builder()
                .titulo("Recurso de Apelação")
                .departamento(Departamento.TRABALHISTA)
                .build());

        mockMvc.perform(post("/api/documentos/" + rascunho.getId() + "/publicar")
                .with(jwt().jwt(builder -> builder.claim("https://lexguard.com/role", "ESTAGIARIO"))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensagem").value("Acesso Negado pelo OPA! Politica de segurança ABAC violada."));
    }
}

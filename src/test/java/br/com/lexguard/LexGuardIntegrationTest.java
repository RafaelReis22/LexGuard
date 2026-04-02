package br.com.lexguard;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.util.UUID;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
public class LexGuardIntegrationTest {

    // Magia do TestContainers: Levanta um banco zerado e real no Docker rapidinho
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        // Injeta os dados fakes do container na API recém levantada do Spring
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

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
        mockMvc.perform(post("/api/documentos/" + UUID.randomUUID() + "/publicar")
                .with(jwt().jwt(builder -> builder.claim("https://lexguard.com/role", "ESTAGIARIO"))))
                .andExpect(status().isForbidden())
                .andExpect(content().string("Acesso Negado pelo OPA! Politica de segurança ABAC violada."));
    }
}

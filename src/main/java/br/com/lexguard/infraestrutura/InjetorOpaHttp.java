package br.com.lexguard.infraestrutura;

import br.com.lexguard.dominio.modelo.Documento;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class InjetorOpaHttp {

    @Value("${opa.url}")
    private String opaUrl;

    public boolean isAutorizado(String action, OpaPayload.OpaUser user, Documento document) {
        
        OpaPayload payload = OpaPayload.builder()
                .input(OpaPayload.OpaInput.builder()
                        .action(action)
                        .user(user)
                        .document(document)
                        .build())
                .build();

        RestTemplate restTemplate = new RestTemplate();
        try {
            OpaResponse response = restTemplate.postForObject(opaUrl, payload, OpaResponse.class);
            return response != null && response.getResult() != null && response.getResult().isAllow();
        } catch (Exception e) {
            System.err.println("Erro Crítico - Comunicação com OPA falhou: " + e.getMessage());
            // Fail-closed system (Se falhar a consulta, ninguém passa)
            return false;
        }
    }
}

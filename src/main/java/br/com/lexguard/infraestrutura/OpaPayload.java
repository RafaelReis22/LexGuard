package br.com.lexguard.infraestrutura;

import br.com.lexguard.dominio.modelo.Documento;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OpaPayload {
    private OpaInput input;

    @Data
    @Builder
    public static class OpaInput {
        private String action;
        private OpaUser user;
        private Documento document;
    }

    @Data
    @Builder
    public static class OpaUser {
        private String id;
        private String role;
        private String department;
    }
}

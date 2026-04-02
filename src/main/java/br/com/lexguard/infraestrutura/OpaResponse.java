package br.com.lexguard.infraestrutura;

import lombok.Data;

@Data
public class OpaResponse {
    private Result result;

    @Data
    public static class Result {
        private boolean allow;
    }
}

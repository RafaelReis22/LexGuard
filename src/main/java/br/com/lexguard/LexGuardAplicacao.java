package br.com.lexguard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LexGuardAplicacao {

    public static void main(String[] args) {
        SpringApplication.run(LexGuardAplicacao.class, args);
        System.out.println("====== LEXGUARD INICIALIZADO COM SUCESSO ======");
    }

}

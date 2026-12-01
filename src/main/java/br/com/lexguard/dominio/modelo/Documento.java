package br.com.lexguard.dominio.modelo;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.envers.Audited;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "documentos")
@Audited
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String titulo;

    @Column(columnDefinition = "TEXT")
    private String conteudo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDocumento status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Departamento departamento;

    @Column(name = "dono_atual_id")
    private String donoAtualId;

    @Column(name = "dono_atual_nome")
    private String donoAtualNome;

    /** Quem fez a última alteração: fica em cada versão auditada, por isso o histórico mostra o autor. */
    @Column(name = "atualizado_por_nome")
    private String atualizadoPorNome;

    private String cliente;

    @Column(name = "numero_processo")
    private String numeroProcesso;

    /** Chave do arquivo no cofre S3; nula enquanto nenhum arquivo foi enviado. */
    @Column(name = "arquivo_chave")
    private String arquivoChave;

    @Column(name = "arquivo_nome")
    private String arquivoNome;

    @Column(name = "criado_em")
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void aoCriar() {
        this.criadoEm = LocalDateTime.now();
        this.atualizadoEm = LocalDateTime.now();
        if(this.status == null) {
            this.status = StatusDocumento.RASCUNHO;
        }
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.atualizadoEm = LocalDateTime.now();
    }
}

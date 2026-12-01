package br.com.lexguard.infraestrutura;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;

import java.net.URI;
import java.time.Duration;

@Service
public class ServicoArmazenamentoS3 {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final String bucketName = "lexguard-documentos-confidenciais";

    public ServicoArmazenamentoS3() {
        // Usa as chaves secretas do nosso contêiner Docker S3 (MinIO)
        StaticCredentialsProvider credentials = StaticCredentialsProvider.create(
                AwsBasicCredentials.create("lexguard_s3_admin", "lexguard_s3_password")
        );

        // Algoritmo Oficial de Nuvem da Amazon AWS SDK apontado p/ a máquina local
        this.s3Client = S3Client.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(credentials)
                .endpointOverride(URI.create("http://localhost:9000"))
                .forcePathStyle(true) // Flag VITAL para o MinIO local não bugar as URLs
                .build();

        this.s3Presigner = S3Presigner.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(credentials)
                .endpointOverride(URI.create("http://localhost:9000"))
                // Sem path-style o link assinado sai como bucket.localhost:9000 e o MinIO não resolve
                .serviceConfiguration(S3Configuration.builder().pathStyleAccessEnabled(true).build())
                .build();

        // Autocriação de Cofre: Tenta ver se temos que criar a "pasta secreta"
        try {
            s3Client.headBucket(b -> b.bucket(bucketName));
        } catch (Exception e) {
            s3Client.createBucket(b -> b.bucket(bucketName));
        }
    }

    /** Tempo de vida dos links de download gerados pelo cofre. */
    public static final Duration VALIDADE_DO_LINK = Duration.ofMinutes(10);

    /** Guarda o arquivo no bucket confidencial sob a chave informada. */
    public void enviar(String chave, byte[] conteudo, String contentType) {
        s3Client.putObject(PutObjectRequest.builder()
                .bucket(bucketName)
                .key(chave)
                .contentType(contentType)
                .build(), software.amazon.awssdk.core.sync.RequestBody.fromBytes(conteudo));
    }

    /** Gera um link assinado (Presigned URL) que expira em {@link #VALIDADE_DO_LINK}. */
    public String gerarLinkTemporario(String chave) {
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(VALIDADE_DO_LINK)
                .getObjectRequest(builder -> builder.bucket(bucketName).key(chave))
                .build();

        PresignedGetObjectRequest presignedResponse = s3Presigner.presignGetObject(presignRequest);
        return presignedResponse.url().toString();
    }
}

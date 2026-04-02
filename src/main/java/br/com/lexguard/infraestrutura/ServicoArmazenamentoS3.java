package br.com.lexguard.infraestrutura;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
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
                .build();

        // Autocriação de Cofre: Tenta ver se temos que criar a "pasta secreta"
        try {
            s3Client.headBucket(b -> b.bucket(bucketName));
        } catch (Exception e) {
            s3Client.createBucket(b -> b.bucket(bucketName));
        }
    }

    /**
     * Recebe um byte[] e atira no interior da Nuvem gerando um URL link expiráve de autodestruição.
     */
    public String carregarArquivoEGerarLinkSeguro(String nomeArquivo, byte[] conteudo) {
        // 1. Upload brutal para a nuvem
        s3Client.putObject(PutObjectRequest.builder()
                .bucket(bucketName)
                .key(nomeArquivo)
                .build(), software.amazon.awssdk.core.sync.RequestBody.fromBytes(conteudo));

        // 2. Criação do Presigned URL com 10 Minutos de validade
        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofMinutes(10))
                .getObjectRequest(builder -> builder.bucket(bucketName).key(nomeArquivo))
                .build();

        PresignedGetObjectRequest presignedResponse = s3Presigner.presignGetObject(presignRequest);
        
        // Retorna a String que vai parar na tela preta React ou Postman depois (Um link de Download)
        return presignedResponse.url().toString();
    }
}

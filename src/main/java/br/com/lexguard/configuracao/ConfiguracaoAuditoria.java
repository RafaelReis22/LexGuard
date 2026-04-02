package br.com.lexguard.configuracao;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.envers.repository.support.EnversRevisionRepositoryFactoryBean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@Configuration
@EnableJpaAuditing
@EnableJpaRepositories(
    basePackages = "br.com.lexguard", 
    repositoryFactoryBeanClass = EnversRevisionRepositoryFactoryBean.class
)
public class ConfiguracaoAuditoria {
    // Essa configuração solitária e central ativa o ouvinte global de transações do Hibernate.
    // Todas as tabelas anotadas com @Audited sofrerão versionamento transparente.
}

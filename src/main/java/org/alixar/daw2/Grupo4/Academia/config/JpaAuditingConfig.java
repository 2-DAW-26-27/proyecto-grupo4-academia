package org.alixar.daw2.Grupo4.Academia.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Activa la auditoría de JPA: sin esto, @CreatedDate y @LastModifiedDate
 * de la entidad User se quedarían siempre a null (y sin ningún error).
 */
@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
}

package com.goldenlife.backend.config.audit;

import com.goldenlife.backend.common.auditing.AuditContextUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Optional;

/**
 * Enables JPA Auditing and resolves the current auditor from Spring SecurityContext.
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "springSecurityAuditorAware")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> springSecurityAuditorAware() {
        return () -> Optional.of(AuditContextUtils.resolveCurrentAuditor());
    }
}

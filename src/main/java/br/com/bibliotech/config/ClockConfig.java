package br.com.bibliotech.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Fornece o relógio do sistema como bean. Nos testes, basta usar um Clock fixo
 * para simular datas (por exemplo, devoluções em atraso).
 */
@Configuration
public class ClockConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}

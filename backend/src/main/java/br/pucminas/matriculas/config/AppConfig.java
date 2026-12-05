package br.pucminas.matriculas.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    /** Relógio injetável: permite testar regras de período sem depender da data real. */
    @Bean
    Clock clock() {
        return Clock.systemDefaultZone();
    }
}

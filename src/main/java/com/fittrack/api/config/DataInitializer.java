package com.fittrack.api.config;

import com.fittrack.api.model.Aluno;
import com.fittrack.api.repository.AlunoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedDatabase(AlunoRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Aluno("Carlos Eduardo Silva", "carlos.silva@fittrack.com"));
                repository.save(new Aluno("Mariana Costa", "mariana.costa@fittrack.com"));
            }
        };
    }
}
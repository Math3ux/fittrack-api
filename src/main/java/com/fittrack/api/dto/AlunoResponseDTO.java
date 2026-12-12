package com.fittrack.api.dto;

import com.fittrack.api.model.Aluno;

public record AlunoResponseDTO(Long id, String nome, String email) {
    public static AlunoResponseDTO fromEntity(Aluno aluno) {
        return new AlunoResponseDTO(aluno.getId(), aluno.getNome(), aluno.getEmail());
    }
}
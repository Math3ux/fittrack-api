package com.fittrack.api.service;

import com.fittrack.api.dto.AlunoRequestDTO;
import com.fittrack.api.dto.AlunoResponseDTO;
import com.fittrack.api.model.Aluno;
import com.fittrack.api.repository.AlunoRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlunoService {

    private final AlunoRepository repository;

    public AlunoService(AlunoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<AlunoResponseDTO> listarTodos() {
        return repository.findAll().stream()
                .map(AlunoResponseDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public AlunoResponseDTO buscarPorId(Long id) {
        Aluno aluno = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado com ID: " + id));
        return AlunoResponseDTO.fromEntity(aluno);
    }

    @Transactional
    public AlunoResponseDTO criar(AlunoRequestDTO dto) {
        if (repository.existsByEmailIgnoreCase(dto.email().trim())) {
            throw new IllegalArgumentException("Já existe um aluno cadastrado com este e-mail.");
        }
        Aluno aluno = new Aluno(dto.nome().trim(), dto.email().trim().toLowerCase());
        return AlunoResponseDTO.fromEntity(repository.save(aluno));
    }

    @Transactional
    public AlunoResponseDTO atualizar(Long id, AlunoRequestDTO dto) {
        Aluno aluno = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Aluno não encontrado com ID: " + id));

        if (repository.existsByEmailIgnoreCaseAndIdNot(dto.email().trim(), id)) {
            throw new IllegalArgumentException("Já existe outro aluno utilizando este e-mail.");
        }

        aluno.setNome(dto.nome().trim());
        aluno.setEmail(dto.email().trim().toLowerCase());
        return AlunoResponseDTO.fromEntity(repository.save(aluno));
    }

    @Transactional
    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new EntityNotFoundException("Aluno não encontrado com ID: " + id);
        }
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public String exportarCsv() {
        List<Aluno> alunos = repository.findAll();
        StringBuilder csv = new StringBuilder("ID;Nome;Email\n");
        for (Aluno aluno : alunos) {
            csv.append(aluno.getId()).append(";")
                    .append(sanitizarCsv(aluno.getNome())).append(";")
                    .append(sanitizarCsv(aluno.getEmail())).append("\n");
        }
        return csv.toString();
    }

    // Previne CSV Formula Injection ao abrir o arquivo no Excel/LibreOffice
    private String sanitizarCsv(String valor) {
        if (valor == null) return "";
        String limpo = valor.replace(";", ",").replace("\n", " ").replace("\r", " ");
        if (!limpo.isEmpty() && "=+-@".indexOf(limpo.charAt(0)) >= 0) {
            limpo = "'" + limpo;
        }
        return limpo;
    }
}
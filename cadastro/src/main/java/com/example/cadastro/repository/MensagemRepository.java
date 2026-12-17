package com.example.cadastro.repository;

import com.example.cadastro.entity.Mensagem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {
    List<Mensagem> findByObraIdOrderByIdAsc(Long obraId);

    List<Mensagem> findByObraIdAndIdGreaterThanOrderByIdAsc(Long obraId, Long id);
}

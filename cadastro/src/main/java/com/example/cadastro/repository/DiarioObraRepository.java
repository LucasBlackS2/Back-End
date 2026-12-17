package com.example.cadastro.repository;

import com.example.cadastro.entity.DiarioObra;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DiarioObraRepository extends JpaRepository<DiarioObra, Long> {
    List<DiarioObra> findByObraIdOrderByIdDesc(Long obraId);
}

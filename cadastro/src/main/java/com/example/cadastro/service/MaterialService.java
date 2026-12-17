package com.example.cadastro.service;

import com.example.cadastro.entity.Material;
import com.example.cadastro.repository.MaterialRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MaterialService {

    private final MaterialRepository repository;

    public MaterialService(MaterialRepository repository) {
        this.repository = repository;
    }

    public Material salvar(Material material) {
        return repository.save(material);
    }

    public List<Material> listarTodos() {
        return repository.findAll();
    }

    public Optional<Material> atualizar(Long id, Material dados) {
        return repository.findById(id).map(material -> {
            if (dados.getNome() != null) material.setNome(dados.getNome());
            if (dados.getFase() != null) material.setFase(dados.getFase());
            if (dados.getUnidade() != null) material.setUnidade(dados.getUnidade());
            if (dados.getQuantidadeTotal() != null) material.setQuantidadeTotal(dados.getQuantidadeTotal());
            if (dados.getValorTotal() != null) material.setValorTotal(dados.getValorTotal());
            if (dados.getPrecoUnitario() != null) material.setPrecoUnitario(dados.getPrecoUnitario());
            if (dados.getComprado() != null) material.setComprado(dados.getComprado());
            if (dados.getInstalado() != null) material.setInstalado(dados.getInstalado());
            if (dados.getQuantidadeUsada() != null) material.setQuantidadeUsada(dados.getQuantidadeUsada());
            return repository.save(material);
        });
    }

    public void deletar(Long id) {
        repository.deleteById(id);
    }
}

package com.example.cadastro.controller;

import com.example.cadastro.entity.NewObras;
import com.example.cadastro.repository.NewObraRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.security.SecureRandom;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/NewObras")
public class NewObraController {

    private static final SecureRandom RANDOM = new SecureRandom();

    @Autowired
    private NewObraRepository newObrasRepository;

    @Operation(summary = "Lista de novas obras")
    @GetMapping
    public ResponseEntity<List<NewObras>> listarTodas() {
        List<NewObras> obras = newObrasRepository.findAll();
        // Obras criadas antes dos códigos de acesso ganham códigos agora.
        for (NewObras obra : obras) {
            if (garantirCodigos(obra)) {
                newObrasRepository.save(obra);
            }
        }
        return ResponseEntity.ok(obras); // 200
    }

    @Operation(summary = "Buscar uma obra pelo ID")
    @GetMapping("/{id}")
    public ResponseEntity<NewObras> buscar(@PathVariable Long id) {
        return newObrasRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Cadastrados de Novas Obras ")
    @PostMapping
    public ResponseEntity<NewObras> cadastrar(@RequestBody NewObras obra) {
        obra.setCodigoMestre(null);
        obra.setCodigoCliente(null);
        garantirCodigos(obra);
        NewObras novaObra = newObrasRepository.save(obra);
        return ResponseEntity
                .created(URI.create("/NewObras/" + novaObra.getId())) // 201
                .body(novaObra);
    }

    @Operation(summary = "Entrar numa obra com o código do mestre de obras ou do cliente")
    @GetMapping("/acesso/{codigo}")
    public ResponseEntity<?> acessar(@PathVariable String codigo) {
        String c = codigo == null ? "" : codigo.trim().toUpperCase();
        var mestre = newObrasRepository.findByCodigoMestre(c);
        if (mestre.isPresent()) {
            return ResponseEntity.ok(Map.of("papel", "MESTRE", "obra", mestre.get()));
        }
        var cliente = newObrasRepository.findByCodigoCliente(c);
        if (cliente.isPresent()) {
            return ResponseEntity.ok(Map.of("papel", "CLIENTE", "obra", cliente.get()));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("success", false, "message", "Código não encontrado"));
    }

    @Operation(summary = "atualizer as obras ")
    @PutMapping("/{id}")
    public ResponseEntity<NewObras> atualizar(
            @PathVariable Long id,
            @RequestBody NewObras obraAtualizada) {

        return newObrasRepository.findById(id)
                .map(obra -> {
                    obra.setNome(obraAtualizada.getNome());
                    obra.setMetragem(obraAtualizada.getMetragem());
                    obra.setDias(obraAtualizada.getDias());
                    if (obraAtualizada.getTipoProjeto() != null) {
                        obra.setTipoProjeto(obraAtualizada.getTipoProjeto());
                    }
                    return ResponseEntity.ok(newObrasRepository.save(obra)); // 200
                })
                .orElse(ResponseEntity.notFound().build()); // 404
    }

    @Operation(summary = "deletar obras ja finalizada ")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        if (!newObrasRepository.existsById(id)) {
            return ResponseEntity.notFound().build(); // 404
        }
        newObrasRepository.deleteById(id);
        return ResponseEntity.ok().build(); // 200
    }

    /** Preenche os códigos que faltam. Retorna true se mudou algo. */
    private boolean garantirCodigos(NewObras obra) {
        boolean mudou = false;
        if (obra.getCodigoMestre() == null || obra.getCodigoMestre().isBlank()) {
            obra.setCodigoMestre(novoCodigo("M"));
            mudou = true;
        }
        if (obra.getCodigoCliente() == null || obra.getCodigoCliente().isBlank()) {
            obra.setCodigoCliente(novoCodigo("C"));
            mudou = true;
        }
        return mudou;
    }

    // Ex.: M48213 para o mestre, C90377 para o cliente.
    private String novoCodigo(String prefixo) {
        String codigo;
        do {
            codigo = prefixo + String.format("%05d", RANDOM.nextInt(100000));
        } while (newObrasRepository.existsByCodigoMestreOrCodigoCliente(codigo, codigo));
        return codigo;
    }
}

package com.example.cadastro.controller;

import com.example.cadastro.entity.DiarioObra;
import com.example.cadastro.repository.DiarioObraRepository;
import com.example.cadastro.repository.NewObraRepository;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/diario")
public class DiarioObraController {

    private static final Set<String> PAPEIS = Set.of("ARQUITETO", "MESTRE", "CLIENTE");
    // ~3 MB de texto base64 por foto.
    private static final int TAMANHO_MAXIMO_FOTO = 3_000_000;

    private final DiarioObraRepository repository;
    private final NewObraRepository obraRepository;

    public DiarioObraController(DiarioObraRepository repository, NewObraRepository obraRepository) {
        this.repository = repository;
        this.obraRepository = obraRepository;
    }

    @Operation(summary = "Registros do diário de uma obra, do mais novo para o mais antigo")
    @GetMapping
    public List<DiarioObra> listar(@RequestParam Long obraId) {
        return repository.findByObraIdOrderByIdDesc(obraId);
    }

    @Operation(summary = "Novo registro no diário (texto e foto opcional)")
    @PostMapping
    public ResponseEntity<?> criar(@RequestBody DiarioObra registro) {
        if (registro.getObraId() == null || !obraRepository.existsById(registro.getObraId())) {
            return erro(HttpStatus.BAD_REQUEST, "Obra inválida");
        }
        if (registro.getTexto() == null || registro.getTexto().isBlank()) {
            return erro(HttpStatus.BAD_REQUEST, "Escreva o que foi feito");
        }
        if (registro.getAutorNome() == null || registro.getAutorNome().isBlank()
                || registro.getPapel() == null || !PAPEIS.contains(registro.getPapel())) {
            return erro(HttpStatus.BAD_REQUEST, "Autor ou papel inválido");
        }
        String foto = registro.getFoto();
        if (foto != null && !foto.isBlank()) {
            if (!foto.startsWith("data:image/")) {
                return erro(HttpStatus.BAD_REQUEST, "Foto em formato inválido");
            }
            if (foto.length() > TAMANHO_MAXIMO_FOTO) {
                return erro(HttpStatus.PAYLOAD_TOO_LARGE, "Foto muito grande");
            }
        } else {
            registro.setFoto(null);
        }
        registro.setId(null);
        registro.setCriadoEm(null);
        registro.setTexto(registro.getTexto().trim());
        DiarioObra salvo = repository.save(registro);
        return ResponseEntity.created(URI.create("/diario/" + salvo.getId())).body(salvo);
    }

    @Operation(summary = "Apagar registro do diário")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagar(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    private ResponseEntity<?> erro(HttpStatus status, String mensagem) {
        return ResponseEntity.status(status).body(Map.of("success", false, "message", mensagem));
    }
}

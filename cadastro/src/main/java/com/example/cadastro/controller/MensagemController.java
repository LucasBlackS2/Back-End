package com.example.cadastro.controller;

import com.example.cadastro.entity.Mensagem;
import com.example.cadastro.repository.MensagemRepository;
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
@RequestMapping("/mensagens")
public class MensagemController {

    private static final Set<String> PAPEIS = Set.of("ARQUITETO", "MESTRE", "CLIENTE");

    private final MensagemRepository repository;
    private final NewObraRepository obraRepository;

    public MensagemController(MensagemRepository repository, NewObraRepository obraRepository) {
        this.repository = repository;
        this.obraRepository = obraRepository;
    }

    @Operation(summary = "Mensagens do mural de uma obra (use depoisDe para buscar só as novas)")
    @GetMapping
    public List<Mensagem> listar(@RequestParam Long obraId,
                                 @RequestParam(required = false) Long depoisDe) {
        if (depoisDe != null) {
            return repository.findByObraIdAndIdGreaterThanOrderByIdAsc(obraId, depoisDe);
        }
        return repository.findByObraIdOrderByIdAsc(obraId);
    }

    @Operation(summary = "Enviar mensagem, aviso, dúvida ou pedido de material")
    @PostMapping
    public ResponseEntity<?> enviar(@RequestBody Mensagem mensagem) {
        if (mensagem.getObraId() == null || !obraRepository.existsById(mensagem.getObraId())) {
            return erro(HttpStatus.BAD_REQUEST, "Obra inválida");
        }
        if (mensagem.getTexto() == null || mensagem.getTexto().isBlank()) {
            return erro(HttpStatus.BAD_REQUEST, "A mensagem está vazia");
        }
        if (mensagem.getAutorNome() == null || mensagem.getAutorNome().isBlank()) {
            return erro(HttpStatus.BAD_REQUEST, "Informe o nome de quem enviou");
        }
        if (mensagem.getPapel() == null || !PAPEIS.contains(mensagem.getPapel())) {
            return erro(HttpStatus.BAD_REQUEST, "Papel deve ser ARQUITETO, MESTRE ou CLIENTE");
        }
        mensagem.setId(null);
        mensagem.setCriadaEm(null);
        mensagem.setResolvida(false);
        mensagem.setTexto(mensagem.getTexto().trim());
        Mensagem salva = repository.save(mensagem);
        return ResponseEntity.created(URI.create("/mensagens/" + salva.getId())).body(salva);
    }

    @Operation(summary = "Marcar dúvida ou pedido como resolvido (ou reabrir)")
    @PutMapping("/{id}/resolvida")
    public ResponseEntity<?> resolver(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        boolean resolvida = Boolean.TRUE.equals(body.get("resolvida"));
        return repository.findById(id)
                .<ResponseEntity<?>>map(m -> {
                    m.setResolvida(resolvida);
                    return ResponseEntity.ok(repository.save(m));
                })
                .orElse(erro(HttpStatus.NOT_FOUND, "Mensagem não encontrada"));
    }

    @Operation(summary = "Apagar mensagem")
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

package com.example.cadastro.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Mensagem do mural da obra: conversa entre arquiteto, mestre de obras e cliente.
@Entity
@Table(name = "mensagens", indexes = @Index(name = "idx_mensagens_obra", columnList = "obraId"))
public class Mensagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long obraId;

    @Column(nullable = false, length = 120)
    private String autorNome;

    // ARQUITETO, MESTRE ou CLIENTE
    @Column(nullable = false, length = 20)
    private String papel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoMensagem tipo = TipoMensagem.MENSAGEM;

    @Column(nullable = false, length = 2000)
    private String texto;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    // Dúvidas e pedidos de material podem ser marcados como resolvidos.
    @Column(nullable = false)
    private Boolean resolvida = false;

    @PrePersist
    void antesDeSalvar() {
        if (criadaEm == null) criadaEm = LocalDateTime.now();
        if (tipo == null) tipo = TipoMensagem.MENSAGEM;
        if (resolvida == null) resolvida = false;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getObraId() { return obraId; }
    public void setObraId(Long obraId) { this.obraId = obraId; }
    public String getAutorNome() { return autorNome; }
    public void setAutorNome(String autorNome) { this.autorNome = autorNome; }
    public String getPapel() { return papel; }
    public void setPapel(String papel) { this.papel = papel; }
    public TipoMensagem getTipo() { return tipo; }
    public void setTipo(TipoMensagem tipo) { this.tipo = tipo; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
    public void setCriadaEm(LocalDateTime criadaEm) { this.criadaEm = criadaEm; }
    public Boolean getResolvida() { return resolvida; }
    public void setResolvida(Boolean resolvida) { this.resolvida = resolvida; }
}

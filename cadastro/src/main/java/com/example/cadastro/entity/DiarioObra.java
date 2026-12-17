package com.example.cadastro.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Registro do diário de obra: o que foi feito no dia, com uma foto opcional.
@Entity
@Table(name = "diario_obra", indexes = @Index(name = "idx_diario_obra", columnList = "obraId"))
public class DiarioObra {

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

    @Column(nullable = false, length = 2000)
    private String texto;

    // Etapa do cronograma a que o registro se refere (opcional).
    @Column(length = 60)
    private String etapa;

    // Foto em data URI (data:image/jpeg;base64,...). O app reduz a imagem antes de enviar.
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String foto;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void antesDeSalvar() {
        if (criadoEm == null) criadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getObraId() { return obraId; }
    public void setObraId(Long obraId) { this.obraId = obraId; }
    public String getAutorNome() { return autorNome; }
    public void setAutorNome(String autorNome) { this.autorNome = autorNome; }
    public String getPapel() { return papel; }
    public void setPapel(String papel) { this.papel = papel; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public String getEtapa() { return etapa; }
    public void setEtapa(String etapa) { this.etapa = etapa; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public void setCriadoEm(LocalDateTime criadoEm) { this.criadoEm = criadoEm; }
}

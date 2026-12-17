package com.example.cadastro.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum tipoProjeto {
    Casa("0 - Casa", "Casa"),
    Edifício("1 - Edificio", "Edifício"),
    ProjetoDiferente("2 - Projeto Diferente", "Projeto Diferente");

    private final String descricao;
    private final String rotulo;

    tipoProjeto(String descricao, String rotulo) {
        this.descricao = descricao;
        this.rotulo = rotulo;
    }

    public String getDescricao() {
        return descricao;
    }

    @JsonValue
    public String getRotulo() {
        return rotulo;
    }

    // Aceita "Projeto Diferente", "ProjetoDiferente", "2 - Projeto Diferente" ou "2".
    @JsonCreator
    public static tipoProjeto fromValue(String valor) {
        if (valor == null) {
            return null;
        }
        String v = valor.trim();
        for (tipoProjeto t : values()) {
            if (t.name().equalsIgnoreCase(v)
                    || t.rotulo.equalsIgnoreCase(v)
                    || t.descricao.equalsIgnoreCase(v)
                    || String.valueOf(t.ordinal()).equals(v)) {
                return t;
            }
        }
        throw new IllegalArgumentException("Tipo de projeto inválido: " + valor);
    }
}

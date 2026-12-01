
package br.com.medaltracker.model;

public enum CorMedalha {
    OURO("Ouro"),
    PRATA("Prata"),
    BRONZE("Bronze");

    private final String descricao;

    CorMedalha(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}

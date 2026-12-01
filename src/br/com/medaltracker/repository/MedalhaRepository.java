
package br.com.medaltracker.repository;

import br.com.medaltracker.model.CorMedalha;
import br.com.medaltracker.model.Medalha;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

public class MedalhaRepository {

    public static final String SEPARADOR = ";";
    private static final String CABECALHO =
        "id;ano;campeonato;categoria;cor;individual";

    private final Path arquivo;

    public MedalhaRepository(String caminho) {
        this.arquivo = Paths.get(caminho);
    }

    public List<Medalha> carregar() throws IOException {
        List<Medalha> medalhas = new ArrayList<>();

        if (!Files.exists(arquivo)) {
            return medalhas;
        }

        List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);

        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();

            if (linha.isEmpty() || linha.equals(CABECALHO)) {
                continue;
            }

            try {
                medalhas.add(converterLinha(linha));
            } catch (IllegalArgumentException e) {
                System.err.println("Linha " + (i + 1)
                    + " do arquivo ignorada (formato inválido): " + linha);
            }
        }

        return medalhas;
    }

    public void salvar(List<Medalha> medalhas) throws IOException {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO);

        for (Medalha medalha : medalhas) {
            linhas.add(converterMedalha(medalha));
        }

        // Grava em um arquivo temporário e depois substitui o original,
        // para não corromper os dados se a gravação falhar no meio.
        Path temporario = arquivo.resolveSibling(arquivo.getFileName() + ".tmp");
        Files.write(temporario, linhas, StandardCharsets.UTF_8);
        Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
    }

    private Medalha converterLinha(String linha) {
        String[] campos = linha.split(SEPARADOR, -1);

        if (campos.length != 6) {
            throw new IllegalArgumentException("Quantidade de campos inválida");
        }

        int id = Integer.parseInt(campos[0]);
        int ano = Integer.parseInt(campos[1]);
        String campeonato = campos[2];
        String categoria = campos[3];
        CorMedalha cor = CorMedalha.valueOf(campos[4]);
        boolean individual = Boolean.parseBoolean(campos[5]);

        return new Medalha(id, ano, campeonato, categoria, cor, individual);
    }

    private String converterMedalha(Medalha medalha) {
        return medalha.getId() + SEPARADOR
            + medalha.getAno() + SEPARADOR
            + medalha.getCampeonato() + SEPARADOR
            + medalha.getCategoria() + SEPARADOR
            + medalha.getCor().name() + SEPARADOR
            + medalha.isIndividual();
    }
}


package br.com.medaltracker.service;

import br.com.medaltracker.model.CorMedalha;
import br.com.medaltracker.model.Medalha;
import br.com.medaltracker.repository.MedalhaRepository;

import java.io.IOException;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MedalhaService {

    public static final int ANO_MINIMO = 1900;

    private final MedalhaRepository repository;
    private final List<Medalha> medalhas;
    private int proximoId;

    public MedalhaService(MedalhaRepository repository) throws IOException {
        this.repository = repository;
        this.medalhas = new ArrayList<>(repository.carregar());
        this.proximoId = calcularProximoId();
    }

    public Medalha cadastrar(int ano, String campeonato, String categoria,
                             CorMedalha cor, boolean individual) throws IOException {
        validar(ano, campeonato, categoria, cor);

        Medalha medalha = new Medalha(
            proximoId++, ano, campeonato.trim(), categoria.trim(), cor, individual
        );

        medalhas.add(medalha);
        repository.salvar(medalhas);
        return medalha;
    }

    public List<Medalha> listar() {
        return Collections.unmodifiableList(medalhas);
    }

    public int quantidade() {
        return medalhas.size();
    }

    public int quantidadePorCor(CorMedalha cor) {
        int quantidade = 0;

        for (Medalha medalha : medalhas) {
            if (medalha.getCor() == cor) {
                quantidade++;
            }
        }

        return quantidade;
    }

    public int quantidadeIndividuais() {
        int quantidade = 0;

        for (Medalha medalha : medalhas) {
            if (medalha.isIndividual()) {
                quantidade++;
            }
        }

        return quantidade;
    }

    public boolean atualizar(int id, int ano, String campeonato, String categoria,
                             CorMedalha cor, boolean individual) throws IOException {
        validar(ano, campeonato, categoria, cor);

        Medalha medalha = buscarPorId(id);

        if (medalha == null) {
            return false;
        }

        medalha.setAno(ano);
        medalha.setCampeonato(campeonato.trim());
        medalha.setCategoria(categoria.trim());
        medalha.setCor(cor);
        medalha.setIndividual(individual);

        repository.salvar(medalhas);
        return true;
    }

    public boolean excluir(int id) throws IOException {
        Medalha medalha = buscarPorId(id);

        if (medalha == null) {
            return false;
        }

        medalhas.remove(medalha);
        repository.salvar(medalhas);
        return true;
    }

    public Medalha buscarPorId(int id) {
        for (Medalha medalha : medalhas) {
            if (medalha.getId() == id) {
                return medalha;
            }
        }

        return null;
    }

    private void validar(int ano, String campeonato, String categoria, CorMedalha cor) {
        int anoAtual = Year.now().getValue();

        if (ano < ANO_MINIMO || ano > anoAtual) {
            throw new IllegalArgumentException(
                "O ano deve estar entre " + ANO_MINIMO + " e " + anoAtual + "."
            );
        }

        validarTexto(campeonato, "Campeonato");
        validarTexto(categoria, "Categoria");

        if (cor == null) {
            throw new IllegalArgumentException("Selecione a cor da medalha.");
        }
    }

    private void validarTexto(String texto, String nomeCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException(
                "O campo " + nomeCampo + " não pode ficar vazio."
            );
        }

        if (texto.contains(MedalhaRepository.SEPARADOR)) {
            throw new IllegalArgumentException(
                "O campo " + nomeCampo + " não pode conter o caractere \""
                    + MedalhaRepository.SEPARADOR + "\"."
            );
        }
    }

    private int calcularProximoId() {
        int maiorId = 0;

        for (Medalha medalha : medalhas) {
            if (medalha.getId() > maiorId) {
                maiorId = medalha.getId();
            }
        }

        return maiorId + 1;
    }
}

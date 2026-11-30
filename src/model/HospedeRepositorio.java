package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Guarda a lista de hóspedes. */
public class HospedeRepositorio {

    private final List<Hospede> hospedes = new ArrayList<>();

    public void adicionar(Hospede hospede) {
        hospedes.add(hospede);
    }

    public void remover(Hospede hospede) {
        hospedes.remove(hospede);
    }

    public List<Hospede> listar() {
        return Collections.unmodifiableList(hospedes);
    }

    /** Procura pelo nome ou pelo CPF. Texto em branco devolve todos. */
    public List<Hospede> buscar(String texto) {
        String t = texto.trim().toLowerCase();
        List<Hospede> resultado = new ArrayList<>();
        for (Hospede h : hospedes) {
            if (t.isEmpty() || h.getNome().toLowerCase().contains(t) || h.getCpf().contains(t)) {
                resultado.add(h);
            }
        }
        return resultado;
    }

    public Hospede buscarPorCpf(String cpf) {
        for (Hospede h : hospedes) {
            if (h.getCpf().equals(cpf)) {
                return h;
            }
        }
        return null;
    }

    /** @return true se já existe outro hóspede com esse CPF (ignora o que está sendo editado) */
    public boolean existeCpf(String cpf, Hospede ignorar) {
        for (Hospede h : hospedes) {
            if (h != ignorar && h.getCpf().equals(cpf)) {
                return true;
            }
        }
        return false;
    }

    public int total() {
        return hospedes.size();
    }

    public void substituirPor(HospedeRepositorio outro) {
        hospedes.clear();
        hospedes.addAll(outro.hospedes);
    }
}

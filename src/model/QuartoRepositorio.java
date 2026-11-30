package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Guarda a lista de quartos. */
public class QuartoRepositorio {

    public static final String[] ORDENS = { "Nome", "Menor preço", "Maior preço", "Melhor avaliação" };

    private final List<Quarto> quartos = new ArrayList<>();
    private int proximoCodigo = 1;

    public void adicionar(Quarto quarto) {
        quarto.setCodigo(proximoCodigo++);
        quartos.add(quarto);
    }

    /** Usado ao carregar o arquivo: mantém o código que o quarto já tinha. */
    public void adicionarComCodigo(Quarto quarto, int codigo) {
        quarto.setCodigo(codigo);
        quartos.add(quarto);
        proximoCodigo = Math.max(proximoCodigo, codigo + 1);
    }

    public void remover(Quarto quarto) {
        quartos.remove(quarto);
    }

    public List<Quarto> listar() {
        return Collections.unmodifiableList(quartos);
    }

    public Quarto buscarPorCodigo(int codigo) {
        for (Quarto q : quartos) {
            if (q.getCodigo() == codigo) {
                return q;
            }
        }
        return null;
    }

    /**
     * Busca com filtros e ordenação. Filtro vazio (texto em branco, tipo null,
     * preço null) não elimina ninguém. ordem = índice em ORDENS.
     */
    public List<Quarto> buscar(String texto, TipoQuarto tipo, Double precoMaximo, int ordem) {
        String t = texto.trim().toLowerCase();
        List<Quarto> resultado = new ArrayList<>();
        for (Quarto q : quartos) {
            boolean textoOk = t.isEmpty()
                    || q.getNome().toLowerCase().contains(t)
                    || q.getCidade().toLowerCase().contains(t);
            boolean tipoOk = tipo == null || q.getTipo() == tipo;
            boolean precoOk = precoMaximo == null || q.getDiaria() <= precoMaximo;
            if (textoOk && tipoOk && precoOk) {
                resultado.add(q);
            }
        }
        Comparator<Quarto> comparador;
        switch (ordem) {
            case 1:
                comparador = (a, b) -> Double.compare(a.getDiaria(), b.getDiaria());
                break;
            case 2:
                comparador = (a, b) -> Double.compare(b.getDiaria(), a.getDiaria());
                break;
            case 3:
                comparador = (a, b) -> Double.compare(b.getMedia(), a.getMedia());
                break;
            default:
                comparador = (a, b) -> a.getNome().compareToIgnoreCase(b.getNome());
        }
        resultado.sort(comparador);
        return resultado;
    }

    public int total() {
        return quartos.size();
    }

    public void substituirPor(QuartoRepositorio outro) {
        quartos.clear();
        quartos.addAll(outro.quartos);
        proximoCodigo = outro.proximoCodigo;
    }
}

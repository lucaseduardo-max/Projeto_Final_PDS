package view;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import model.Hospede;
import model.ReservaRepositorio;

/** Ensina a JTable a ler um Hóspede. Mostra a lista que o Controller entregar (com ou sem busca). */
public class HospedeTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUNAS =
        { "Nome", "CPF", "Telefone", "E-mail", "Nacionalidade", "Pet", "Nível" };

    private final transient ReservaRepositorio reservas;
    private transient List<Hospede> exibidos = new ArrayList<>();

    public HospedeTableModel(ReservaRepositorio reservas) {
        this.reservas = reservas;
    }

    @Override
    public int getRowCount() { return exibidos.size(); }

    @Override
    public int getColumnCount() { return COLUNAS.length; }

    @Override
    public String getColumnName(int coluna) { return COLUNAS[coluna]; }

    @Override
    public Class<?> getColumnClass(int coluna) {
        return coluna == 5 ? Boolean.class : String.class;
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Hospede h = exibidos.get(linha);
        switch (coluna) {
            case 0: return h.getNome();
            case 1: return h.getCpf();
            case 2: return h.getTelefone();
            case 3: return h.getEmail();
            case 4: return h.getNacionalidade();
            case 5: return h.isViajaComPet();
            case 6: return Hospede.nivel(reservas.contarEstadias(h));
            default: return null;
        }
    }

    public Hospede getHospede(int linhaDoModelo) {
        return exibidos.get(linhaDoModelo);
    }

    public void setLista(List<Hospede> lista) {
        this.exibidos = new ArrayList<>(lista);
        fireTableDataChanged();
    }
}

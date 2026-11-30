package view;

import java.time.LocalDate;

import javax.swing.table.AbstractTableModel;

import model.Reserva;
import model.ReservaRepositorio;
import model.StatusReserva;

/** Ensina a JTable a ler uma Reserva do Repositório. */
public class ReservaTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUNAS =
        { "Hóspede", "Quarto", "Entrada", "Saída", "Noites", "Pagamento", "Total", "Situação" };

    private final transient ReservaRepositorio repositorio;

    public ReservaTableModel(ReservaRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public int getRowCount() { return repositorio.total(); }

    @Override
    public int getColumnCount() { return COLUNAS.length; }

    @Override
    public String getColumnName(int coluna) { return COLUNAS[coluna]; }

    @Override
    public Class<?> getColumnClass(int coluna) {
        switch (coluna) {
            case 2: case 3: return LocalDate.class;
            case 4: return Integer.class;
            case 6: return Double.class;
            case 7: return StatusReserva.class;
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int linha, int coluna) {
        Reserva r = repositorio.listar().get(linha);
        switch (coluna) {
            case 0: return r.getHospede().getNome();
            case 1: return r.getQuarto().getNome();
            case 2: return r.getEntrada();
            case 3: return r.getSaida();
            case 4: return r.getNoites();
            case 5: return r.getPagamento().toString();
            case 6: return r.getTotal();
            case 7: return r.getStatus();
            default: return null;
        }
    }

    public Reserva getReserva(int linhaDoModelo) {
        return repositorio.listar().get(linhaDoModelo);
    }

    public void atualizar() {
        fireTableDataChanged();
    }
}

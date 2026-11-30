package view;

import java.awt.Color;
import java.awt.Component;
import java.time.LocalDate;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;

import model.StatusReserva;
import util.Formato;

/** Ensina a JTable a desenhar dinheiro, datas e a situação (status) colorida da reserva. */
public class Renderizadores {

    public static void instalar(JTable tabela) {
        tabela.setDefaultRenderer(Double.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void setValue(Object valor) {
                setHorizontalAlignment(SwingConstants.RIGHT);
                setText(valor == null ? "" : Formato.moeda((Double) valor));
            }
        });
        tabela.setDefaultRenderer(LocalDate.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void setValue(Object valor) {
                setHorizontalAlignment(SwingConstants.CENTER);
                setText(valor == null ? "" : Formato.data((LocalDate) valor));
            }
        });
        tabela.setDefaultRenderer(StatusReserva.class, new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                                                           boolean foco, int linha, int coluna) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, valor, selecionada, foco, linha, coluna);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                if (!selecionada) {
                    l.setForeground(corDoStatus((StatusReserva) valor));
                }
                return l;
            }
        });
    }

    private static Color corDoStatus(StatusReserva status) {
        switch (status) {
            case CONFIRMADA: return Tema.AZUL;
            case EM_ANDAMENTO: return Tema.VERDE;
            case CANCELADA: return Tema.VERMELHO;
            default: return Tema.CINZA;
        }
    }
}

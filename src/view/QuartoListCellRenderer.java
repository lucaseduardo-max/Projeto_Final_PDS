package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.ListCellRenderer;

import model.Quarto;
import util.Formato;

/** Desenha cada quarto da lista como um "cartãozinho" de três linhas: nome, local e preço. */
public class QuartoListCellRenderer extends JPanel implements ListCellRenderer<Quarto> {

    private static final long serialVersionUID = 1L;

    private final JLabel lblNome = new JLabel();
    private final JLabel lblLocal = new JLabel();
    private final JLabel lblPreco = new JLabel();

    public QuartoListCellRenderer() {
        setLayout(new GridLayout(3, 1, 0, 1));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        lblNome.setFont(Tema.NEGRITO);
        lblLocal.setForeground(Tema.CINZA);
        lblPreco.setForeground(Tema.AZUL);
        add(lblNome);
        add(lblLocal);
        add(lblPreco);
    }

    @Override
    public Component getListCellRendererComponent(JList<? extends Quarto> lista, Quarto q, int indice,
                                                  boolean selecionado, boolean foco) {
        lblNome.setText(q.getNome());
        lblLocal.setText(q.getCidade() + "  \u2022  " + q.getTipo());
        lblPreco.setText(Formato.moeda(q.getDiaria()) + " por noite  \u2022  "
                + Formato.avaliacao(q.getMedia(), q.getQtdNotas()));
        setBackground(selecionado ? Tema.AZUL_CLARO : Color.WHITE);
        setOpaque(true);
        return this;
    }
}

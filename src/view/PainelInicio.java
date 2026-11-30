package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/** Painel inicial: números gerais do hotel. Só mostra, não decide nada. */
public class PainelInicio extends JPanel {

    private static final long serialVersionUID = 1L;

    private JLabel lblQuartos;
    private JLabel lblHospedes;
    private JLabel lblAtivas;
    private JLabel lblReceita;
    private JProgressBar barOcupacao;
    private JTextArea txtChegadas;

    public PainelInicio() {
        setLayout(new BorderLayout(0, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        setBackground(Tema.FUNDO);

        lblQuartos = new JLabel("0", SwingConstants.CENTER);
        lblHospedes = new JLabel("0", SwingConstants.CENTER);
        lblAtivas = new JLabel("0", SwingConstants.CENTER);
        lblReceita = new JLabel("R$ 0,00", SwingConstants.CENTER);

        JPanel cartoes = new JPanel(new GridLayout(1, 4, 12, 0));
        cartoes.setOpaque(false);
        cartoes.add(criarCartao("Quartos", lblQuartos, Tema.AZUL));
        cartoes.add(criarCartao("Hóspedes", lblHospedes, Tema.VERDE));
        cartoes.add(criarCartao("Reservas ativas", lblAtivas, Tema.DOURADO));
        cartoes.add(criarCartao("Receita", lblReceita, Tema.CINZA));
        add(cartoes, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);

        barOcupacao = new JProgressBar(0, 100);
        barOcupacao.setStringPainted(true);
        barOcupacao.setString("0 de 0 quartos ocupados hoje");
        JPanel boxOcupacao = new JPanel(new BorderLayout());
        boxOcupacao.setBorder(BorderFactory.createTitledBorder("Ocupação de hoje"));
        boxOcupacao.add(barOcupacao, BorderLayout.CENTER);
        centro.add(boxOcupacao, BorderLayout.NORTH);

        txtChegadas = new JTextArea();
        txtChegadas.setEditable(false);
        JScrollPane scroll = new JScrollPane(txtChegadas);
        scroll.setBorder(BorderFactory.createTitledBorder("Próximas chegadas"));
        centro.add(scroll, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);
    }

    private JPanel criarCartao(String titulo, JLabel valor, Color cor) {
        JPanel cartao = new JPanel(new BorderLayout());
        cartao.setBackground(cor);
        cartao.setBorder(BorderFactory.createEmptyBorder(14, 10, 14, 10));
        valor.setFont(Tema.NUMERO);
        valor.setForeground(Color.WHITE);
        JLabel lblTitulo = new JLabel(titulo, SwingConstants.CENTER);
        lblTitulo.setForeground(Color.WHITE);
        cartao.add(valor, BorderLayout.CENTER);
        cartao.add(lblTitulo, BorderLayout.SOUTH);
        return cartao;
    }

    public void setNumeros(int quartos, int hospedes, int ativas, String receita) {
        lblQuartos.setText(String.valueOf(quartos));
        lblHospedes.setText(String.valueOf(hospedes));
        lblAtivas.setText(String.valueOf(ativas));
        lblReceita.setText(receita);
    }

    public void setOcupacao(int ocupados, int total) {
        barOcupacao.setValue(total == 0 ? 0 : ocupados * 100 / total);
        barOcupacao.setString(ocupados + " de " + total + " quartos ocupados hoje");
    }

    public void setChegadas(String texto) {
        txtChegadas.setText(texto);
        txtChegadas.setCaretPosition(0);
    }
}

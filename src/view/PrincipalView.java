package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.event.ChangeListener;

/** Janela única do sistema: faixa de título, menu, abas e barra de status. */
public class PrincipalView extends JFrame {

    private static final long serialVersionUID = 1L;

    public static final int ABA_INICIO = 0;
    public static final int ABA_QUARTOS = 1;
    public static final int ABA_HOSPEDES = 2;
    public static final int ABA_RESERVAS = 3;

    private JPanel contentPane;
    private JTabbedPane abas;
    private JLabel lblStatus;
    private JMenuItem miSalvar;
    private JMenuItem miCarregar;
    private JMenuItem miSair;
    private JMenuItem miSobre;
    private PainelInicio painelInicio;
    private PainelQuartos painelQuartos;
    private PainelHospedes painelHospedes;
    private PainelReservas painelReservas;

    public PrincipalView() {
        setTitle("Hotel Hospedagens");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 1040, 720);
        contentPane = new JPanel(new BorderLayout());
        setContentPane(contentPane);

        // ---------- menu ----------
        JMenuBar menuBar = new JMenuBar();
        JMenu mnArquivo = new JMenu("Arquivo");
        miSalvar = new JMenuItem("Salvar dados");
        miCarregar = new JMenuItem("Carregar dados");
        miSair = new JMenuItem("Sair");
        mnArquivo.add(miSalvar);
        mnArquivo.add(miCarregar);
        mnArquivo.addSeparator();
        mnArquivo.add(miSair);
        JMenu mnAjuda = new JMenu("Ajuda");
        miSobre = new JMenuItem("Sobre");
        mnAjuda.add(miSobre);
        menuBar.add(mnArquivo);
        menuBar.add(mnAjuda);
        setJMenuBar(menuBar);

        // ---------- faixa de título ----------
        JPanel faixa = new JPanel(new BorderLayout());
        faixa.setBackground(Tema.AZUL);
        faixa.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        JLabel lblTitulo = new JLabel("Hotel Hospedagens");
        lblTitulo.setFont(Tema.TITULO);
        lblTitulo.setForeground(Color.WHITE);
        JLabel lblSubtitulo = new JLabel("Quartos, hóspedes e reservas em um só lugar");
        lblSubtitulo.setForeground(Tema.AZUL_CLARO);
        faixa.add(lblTitulo, BorderLayout.CENTER);
        faixa.add(lblSubtitulo, BorderLayout.SOUTH);
        contentPane.add(faixa, BorderLayout.NORTH);

        // ---------- abas ----------
        painelInicio = new PainelInicio();
        painelQuartos = new PainelQuartos();
        painelHospedes = new PainelHospedes();
        painelReservas = new PainelReservas();
        abas = new JTabbedPane();
        abas.addTab("Início", painelInicio);
        abas.addTab("Quartos", painelQuartos);
        abas.addTab("Hóspedes", painelHospedes);
        abas.addTab("Reservas", painelReservas);
        contentPane.add(abas, BorderLayout.CENTER);

        // ---------- barra de status ----------
        lblStatus = new JLabel("Pronto.");
        lblStatus.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        contentPane.add(lblStatus, BorderLayout.SOUTH);

        setLocationRelativeTo(null);
    }

    public PainelInicio getPainelInicio() { return painelInicio; }
    public PainelQuartos getPainelQuartos() { return painelQuartos; }
    public PainelHospedes getPainelHospedes() { return painelHospedes; }
    public PainelReservas getPainelReservas() { return painelReservas; }

    public int getAbaSelecionada() {
        return abas.getSelectedIndex();
    }

    public void setStatus(String texto) {
        lblStatus.setText(texto);
    }

    public void mostrarMensagem(String titulo, String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Erro", JOptionPane.ERROR_MESSAGE);
    }

    public void addAbaListener(ChangeListener l) { abas.addChangeListener(l); }
    public void addSalvarListener(ActionListener l) { miSalvar.addActionListener(l); }
    public void addCarregarListener(ActionListener l) { miCarregar.addActionListener(l); }
    public void addSairListener(ActionListener l) { miSair.addActionListener(l); }
    public void addSobreListener(ActionListener l) { miSobre.addActionListener(l); }
}

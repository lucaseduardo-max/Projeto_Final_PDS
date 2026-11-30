package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.io.File;
import java.time.LocalDate;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

import model.FormaPagamento;
import model.Hospede;
import model.Quarto;
import util.Formato;

/** Aba de reservas: formulário e resumo do valor em cima, tabela com a situação de cada reserva embaixo. */
public class PainelReservas extends JPanel {

    private static final long serialVersionUID = 1L;

    private JComboBox<Hospede> cbHospede;
    private JComboBox<Quarto> cbQuarto;
    private JSpinner spEntrada;
    private JSpinner spSaida;
    private JSpinner spHospedes;
    private JRadioButton rbPix;
    private JRadioButton rbCartao;
    private JRadioButton rbDinheiro;
    private JTextArea txtResumo;
    private JButton btnSimular;
    private JButton btnReservar;
    private JButton btnLimpar;
    private JButton btnCancelar;
    private JButton btnAvaliar;
    private JButton btnLimparCanceladas;
    private JButton btnLimparConcluidas;
    private JButton btnRelatorio;
    private JLabel lblTotal;
    private JTable table;
    private ReservaTableModel tableModel;

    public PainelReservas() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel norte = new JPanel(new BorderLayout(12, 8));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Nova reserva"));
        form.setPreferredSize(new Dimension(540, 190));

        cbHospede = new JComboBox<>();
        cbQuarto = new JComboBox<>();
        spEntrada = criarSeletorDeData(LocalDate.now());
        spSaida = criarSeletorDeData(LocalDate.now().plusDays(1));
        spHospedes = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        rbPix = new JRadioButton("Pix", true);
        rbCartao = new JRadioButton("Cartão");
        rbDinheiro = new JRadioButton("Dinheiro");
        ButtonGroup grupoPagamento = new ButtonGroup();
        grupoPagamento.add(rbPix);
        grupoPagamento.add(rbCartao);
        grupoPagamento.add(rbDinheiro);
        JPanel boxPagamento = new JPanel(new GridLayout(1, 3));
        boxPagamento.add(rbPix);
        boxPagamento.add(rbCartao);
        boxPagamento.add(rbDinheiro);

        form.add(new JLabel("Hóspede:"));
        form.add(cbHospede);
        form.add(new JLabel("Quarto:"));
        form.add(cbQuarto);
        form.add(new JLabel("Entrada:"));
        form.add(spEntrada);
        form.add(new JLabel("Saída:"));
        form.add(spSaida);
        form.add(new JLabel("Nº de hóspedes:"));
        form.add(spHospedes);
        form.add(new JLabel("Pagamento:"));
        form.add(boxPagamento);
        norte.add(form, BorderLayout.WEST);

        txtResumo = new JTextArea();
        txtResumo.setEditable(false);
        txtResumo.setFont(new java.awt.Font(java.awt.Font.MONOSPACED, java.awt.Font.PLAIN, 12));
        JScrollPane scrollResumo = new JScrollPane(txtResumo);
        scrollResumo.setBorder(BorderFactory.createTitledBorder("Resumo do valor"));
        norte.add(scrollResumo, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnSimular = new JButton("Simular valor");
        btnReservar = new JButton("Reservar");
        btnLimpar = new JButton("Limpar");
        botoes.add(btnSimular);
        botoes.add(btnReservar);
        botoes.add(btnLimpar);
        norte.add(botoes, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);

        // Tabela vazia até o Controller entregar o TableModel
        table = new JTable(new DefaultTableModel());
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(Color.LIGHT_GRAY);
        Renderizadores.instalar(table);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel sul = new JPanel(new BorderLayout());
        JPanel botoesTabela = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnCancelar = new JButton("Cancelar reserva");
        btnAvaliar = new JButton("Avaliar estadia");
        btnLimparCanceladas = new JButton("Limpar canceladas");
        botoesTabela.add(btnCancelar);
        botoesTabela.add(btnAvaliar);
        btnLimparConcluidas = new JButton("Limpar concluídas");
        btnRelatorio = new JButton("Gerar relatório");
        botoesTabela.add(btnLimparCanceladas);
        botoesTabela.add(btnLimparConcluidas);
        botoesTabela.add(btnRelatorio);
        sul.add(botoesTabela, BorderLayout.WEST);
        lblTotal = new JLabel("0 reserva(s)");
        sul.add(lblTotal, BorderLayout.EAST);
        add(sul, BorderLayout.SOUTH);
    }

    /** Campo de data com setinhas: o usuário pode digitar ou clicar para mudar o dia. */
    private static JSpinner criarSeletorDeData(LocalDate inicial) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(Formato.aDate(inicial), null, null, Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        return spinner;
    }

    // ---------- tabela ----------

    public void setTableModel(ReservaTableModel model) {
        this.tableModel = model;
        table.setModel(model);
        int[] larguras = { 140, 170, 85, 85, 50, 80, 100, 100 };
        for (int i = 0; i < larguras.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
    }

    public void atualizarTabela() {
        tableModel.atualizar();
    }

    /** @return a reserva da linha escolhida (mesmo com a tabela ordenada) ou null */
    public model.Reserva getReservaSelecionada() {
        int linhaNaTela = table.getSelectedRow();
        if (linhaNaTela < 0) {
            return null;
        }
        return tableModel.getReserva(table.convertRowIndexToModel(linhaNaTela));
    }

    public void setTotal(int total) {
        lblTotal.setText(total + " reserva(s)");
    }

    // ---------- combos ----------

    public void setHospedes(List<Hospede> lista) {
        Hospede atual = (Hospede) cbHospede.getSelectedItem();
        cbHospede.setModel(new DefaultComboBoxModel<>(lista.toArray(new Hospede[0])));
        if (atual != null && lista.contains(atual)) {
            cbHospede.setSelectedItem(atual);
        }
    }

    public void setQuartos(List<Quarto> lista) {
        Quarto atual = (Quarto) cbQuarto.getSelectedItem();
        cbQuarto.setModel(new DefaultComboBoxModel<>(lista.toArray(new Quarto[0])));
        if (atual != null && lista.contains(atual)) {
            cbQuarto.setSelectedItem(atual);
        }
    }

    /** @return o hóspede escolhido ou null se a lista estiver vazia */
    public Hospede getHospedeSelecionado() { return (Hospede) cbHospede.getSelectedItem(); }

    /** @return o quarto escolhido ou null se a lista estiver vazia */
    public Quarto getQuartoSelecionado() { return (Quarto) cbQuarto.getSelectedItem(); }

    // ---------- leitura do formulário ----------

    public LocalDate getEntrada() { return Formato.aLocalDate((Date) spEntrada.getValue()); }
    public LocalDate getSaida() { return Formato.aLocalDate((Date) spSaida.getValue()); }
    public int getNumHospedes() { return (Integer) spHospedes.getValue(); }

    public FormaPagamento getPagamento() {
        if (rbPix.isSelected()) return FormaPagamento.PIX;
        if (rbDinheiro.isSelected()) return FormaPagamento.DINHEIRO;
        return FormaPagamento.CARTAO;
    }

    // ---------- ações da tela ----------

    public void limparFormulario() {
        spEntrada.setValue(Formato.aDate(LocalDate.now()));
        spSaida.setValue(Formato.aDate(LocalDate.now().plusDays(1)));
        spHospedes.setValue(1);
        rbPix.setSelected(true);
        table.clearSelection();
    }

    public void setResumo(String texto) {
        txtResumo.setText(texto);
        txtResumo.setCaretPosition(0);
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
    }

    public boolean confirmar(String pergunta) {
        return JOptionPane.showConfirmDialog(this, pergunta, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Pergunta a nota de 1 a 5 estrelas. @return a nota ou null se o usuário cancelar */
    public Integer pedirNota() {
        Object resposta = JOptionPane.showInputDialog(this, "Qual nota você dá para esta estadia?",
                "Avaliar estadia", JOptionPane.QUESTION_MESSAGE, null,
                new Integer[] { 5, 4, 3, 2, 1 }, 5);
        return (Integer) resposta;
    }

    /**
     * Abre a janela "Salvar como" para o relatório.
     * @return o arquivo .txt escolhido ou null se o usuário cancelar
     */
    public File escolherArquivoRelatorio() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Salvar relatório de reservas");
        chooser.setFileFilter(new FileNameExtensionFilter("Arquivo de texto (*.txt)", "txt"));
        chooser.setSelectedFile(new File("relatorio-reservas.txt"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File arquivo = chooser.getSelectedFile();
        if (!arquivo.getName().toLowerCase().endsWith(".txt")) {
            arquivo = new File(arquivo.getParentFile(), arquivo.getName() + ".txt");
        }
        if (arquivo.exists() && !confirmar("O arquivo " + arquivo.getName() + " já existe. Substituir?")) {
            return null;
        }
        return arquivo;
    }

    // ---------- o Controller escuta ----------

    public void addQuartoSelecionadoListener(ActionListener l) { cbQuarto.addActionListener(l); }
    public void addSimularListener(ActionListener l) { btnSimular.addActionListener(l); }
    public void addReservarListener(ActionListener l) { btnReservar.addActionListener(l); }
    public void addLimparListener(ActionListener l) { btnLimpar.addActionListener(l); }
    public void addCancelarListener(ActionListener l) { btnCancelar.addActionListener(l); }
    public void addAvaliarListener(ActionListener l) { btnAvaliar.addActionListener(l); }
    public void addLimparCanceladasListener(ActionListener l) { btnLimparCanceladas.addActionListener(l); }
    public void addLimparConcluidasListener(ActionListener l) { btnLimparConcluidas.addActionListener(l); }
    public void addRelatorioListener(ActionListener l) { btnRelatorio.addActionListener(l); }
}
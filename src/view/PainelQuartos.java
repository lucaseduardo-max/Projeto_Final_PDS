package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;

import model.Quarto;
import model.QuartoRepositorio;
import model.TipoQuarto;
import util.Formato;

/** Aba de quartos: lista de cartões com filtros à esquerda e o formulário do quarto escolhido à direita. */
public class PainelQuartos extends JPanel {

    private static final long serialVersionUID = 1L;
    private static final int PRECO_MAXIMO_SLIDER = 1000;

    // filtros
    private JTextField txtBusca;
    private JComboBox<Object> cbFiltroTipo;
    private JSlider slPrecoMax;
    private JLabel lblPrecoMax;
    private JComboBox<String> cbOrdem;
    private JLabel lblContagem;
    private DefaultListModel<Quarto> listModel;
    private JList<Quarto> lista;

    // formulário
    private JTextField txtNome;
    private JTextField txtCidade;
    private JComboBox<TipoQuarto> cbTipo;
    private JSpinner spDiaria;
    private JSlider slCapacidade;
    private JLabel lblCapacidade;
    private JCheckBox chkWifi;
    private JCheckBox chkCafe;
    private JCheckBox chkEstacionamento;
    private JCheckBox chkAr;
    private JTextArea txtDescricao;
    private JLabel lblAvaliacao;
    private JButton btnNovo;
    private JButton btnSalvar;
    private JButton btnExcluir;

    public PainelQuartos() {
        setLayout(new BorderLayout(12, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // ---------- lado esquerdo: filtros + lista ----------
        JPanel esquerda = new JPanel(new BorderLayout(0, 8));
        esquerda.setPreferredSize(new Dimension(390, 0));

        JPanel filtros = new JPanel(new GridLayout(0, 1, 0, 4));

        txtBusca = new JTextField();
        JPanel boxBusca = new JPanel(new BorderLayout());
        boxBusca.setBorder(BorderFactory.createTitledBorder("Buscar por nome ou cidade"));
        boxBusca.add(txtBusca, BorderLayout.CENTER);
        filtros.add(boxBusca);

        Object[] tipos = new Object[TipoQuarto.values().length + 1];
        tipos[0] = "Todos os tipos";
        for (int i = 0; i < TipoQuarto.values().length; i++) {
            tipos[i + 1] = TipoQuarto.values()[i];
        }
        cbFiltroTipo = new JComboBox<>(tipos);
        JPanel boxTipo = new JPanel(new BorderLayout());
        boxTipo.setBorder(BorderFactory.createTitledBorder("Tipo"));
        boxTipo.add(cbFiltroTipo, BorderLayout.CENTER);
        filtros.add(boxTipo);

        slPrecoMax = new JSlider(50, PRECO_MAXIMO_SLIDER, PRECO_MAXIMO_SLIDER);
        slPrecoMax.setMajorTickSpacing(250);
        slPrecoMax.setPaintTicks(true);
        lblPrecoMax = new JLabel("Qualquer preço");
        JPanel boxPreco = new JPanel(new BorderLayout());
        boxPreco.setBorder(BorderFactory.createTitledBorder("Diária máxima"));
        boxPreco.add(lblPrecoMax, BorderLayout.NORTH);
        boxPreco.add(slPrecoMax, BorderLayout.CENTER);
        filtros.add(boxPreco);

        cbOrdem = new JComboBox<>(QuartoRepositorio.ORDENS);
        JPanel boxOrdem = new JPanel(new BorderLayout());
        boxOrdem.setBorder(BorderFactory.createTitledBorder("Ordenar por"));
        boxOrdem.add(cbOrdem, BorderLayout.CENTER);
        filtros.add(boxOrdem);

        esquerda.add(filtros, BorderLayout.NORTH);

        listModel = new DefaultListModel<>();
        lista = new JList<>(listModel);
        lista.setCellRenderer(new QuartoListCellRenderer());
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        esquerda.add(new JScrollPane(lista), BorderLayout.CENTER);

        lblContagem = new JLabel("0 quartos");
        esquerda.add(lblContagem, BorderLayout.SOUTH);

        add(esquerda, BorderLayout.WEST);

        // ---------- lado direito: formulário ----------
        JPanel direita = new JPanel(new BorderLayout(0, 10));
        direita.setBorder(BorderFactory.createTitledBorder("Dados do quarto"));

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        txtNome = new JTextField();
        txtCidade = new JTextField();
        cbTipo = new JComboBox<>(TipoQuarto.values());
        spDiaria = new JSpinner(new SpinnerNumberModel(200.0, 10.0, 10000.0, 10.0));
        spDiaria.setEditor(new JSpinner.NumberEditor(spDiaria, "#,##0.00"));
        slCapacidade = new JSlider(1, 10, 2);
        slCapacidade.setMajorTickSpacing(1);
        slCapacidade.setPaintTicks(true);
        slCapacidade.setSnapToTicks(true);
        lblCapacidade = new JLabel("2 hóspede(s)");
        JPanel boxCapacidade = new JPanel(new BorderLayout());
        boxCapacidade.add(slCapacidade, BorderLayout.CENTER);
        boxCapacidade.add(lblCapacidade, BorderLayout.EAST);

        chkWifi = new JCheckBox("Wi-Fi");
        chkCafe = new JCheckBox("Café da manhã");
        chkEstacionamento = new JCheckBox("Estacionamento");
        chkAr = new JCheckBox("Ar-condicionado");
        JPanel boxComodidades = new JPanel(new GridLayout(2, 2));
        boxComodidades.add(chkWifi);
        boxComodidades.add(chkCafe);
        boxComodidades.add(chkEstacionamento);
        boxComodidades.add(chkAr);

        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("Cidade:"));
        form.add(txtCidade);
        form.add(new JLabel("Tipo:"));
        form.add(cbTipo);
        form.add(new JLabel("Diária (R$):"));
        form.add(spDiaria);
        form.add(new JLabel("Capacidade:"));
        form.add(boxCapacidade);
        form.add(new JLabel("Comodidades:"));
        form.add(boxComodidades);
        direita.add(form, BorderLayout.NORTH);

        txtDescricao = new JTextArea(4, 20);
        txtDescricao.setLineWrap(true);
        txtDescricao.setWrapStyleWord(true);
        JScrollPane scrollDescricao = new JScrollPane(txtDescricao);
        scrollDescricao.setBorder(BorderFactory.createTitledBorder("Descrição"));
        direita.add(scrollDescricao, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new BorderLayout());
        lblAvaliacao = new JLabel(" ");
        lblAvaliacao.setFont(Tema.NEGRITO);
        lblAvaliacao.setForeground(Tema.DOURADO);
        rodape.add(lblAvaliacao, BorderLayout.WEST);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnNovo = new JButton("Novo");
        btnSalvar = new JButton("Adicionar quarto");
        btnExcluir = new JButton("Excluir");
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        rodape.add(botoes, BorderLayout.EAST);
        direita.add(rodape, BorderLayout.SOUTH);

        add(direita, BorderLayout.CENTER);

        // pequenos efeitos que são só visuais (os rótulos acompanham os controles)
        slCapacidade.addChangeListener(e -> lblCapacidade.setText(slCapacidade.getValue() + " hóspede(s)"));
        slPrecoMax.addChangeListener(e -> lblPrecoMax.setText(getPrecoMaximo() == null
                ? "Qualquer preço" : "Até " + Formato.moeda(slPrecoMax.getValue())));
    }

    // ---------- lista ----------

    public void setQuartos(List<Quarto> quartos) {
        listModel.clear();
        for (Quarto q : quartos) {
            listModel.addElement(q);
        }
    }

    /** @return o quarto escolhido na lista ou null */
    public Quarto getQuartoSelecionado() {
        return lista.getSelectedValue();
    }

    public void setContagem(int exibidos, int total) {
        lblContagem.setText(exibidos == total
                ? total + " quarto(s)"
                : exibidos + " de " + total + " quarto(s)");
    }

    // ---------- leitura dos filtros ----------

    public String getBusca() { return txtBusca.getText(); }

    /** @return o tipo escolhido ou null se estiver em "Todos os tipos" */
    public TipoQuarto getFiltroTipo() {
        Object item = cbFiltroTipo.getSelectedItem();
        return item instanceof TipoQuarto ? (TipoQuarto) item : null;
    }

    /** @return a diária máxima ou null se o controle estiver no máximo (sem limite) */
    public Double getPrecoMaximo() {
        return slPrecoMax.getValue() >= PRECO_MAXIMO_SLIDER ? null : (double) slPrecoMax.getValue();
    }

    public int getOrdem() { return cbOrdem.getSelectedIndex(); }

    // ---------- leitura do formulário ----------

    public String getNome() { return txtNome.getText().trim(); }
    public String getCidade() { return txtCidade.getText().trim(); }
    public TipoQuarto getTipo() { return (TipoQuarto) cbTipo.getSelectedItem(); }
    public double getDiaria() { return ((Number) spDiaria.getValue()).doubleValue(); }
    public int getCapacidade() { return slCapacidade.getValue(); }
    public boolean isWifi() { return chkWifi.isSelected(); }
    public boolean isCafe() { return chkCafe.isSelected(); }
    public boolean isEstacionamento() { return chkEstacionamento.isSelected(); }
    public boolean isArCondicionado() { return chkAr.isSelected(); }
    public String getDescricao() { return txtDescricao.getText().trim(); }

    // ---------- ações da tela ----------

    public void preencherFormulario(Quarto q) {
        txtNome.setText(q.getNome());
        txtCidade.setText(q.getCidade());
        cbTipo.setSelectedItem(q.getTipo());
        spDiaria.setValue(q.getDiaria());
        slCapacidade.setValue(q.getCapacidade());
        chkWifi.setSelected(q.isWifi());
        chkCafe.setSelected(q.isCafe());
        chkEstacionamento.setSelected(q.isEstacionamento());
        chkAr.setSelected(q.isArCondicionado());
        txtDescricao.setText(q.getDescricao());
        lblAvaliacao.setText(Formato.avaliacao(q.getMedia(), q.getQtdNotas()));
        btnSalvar.setText("Salvar alterações");
    }

    public void limparFormulario() {
        txtNome.setText("");
        txtCidade.setText("");
        cbTipo.setSelectedIndex(0);
        spDiaria.setValue(200.0);
        slCapacidade.setValue(2);
        chkWifi.setSelected(false);
        chkCafe.setSelected(false);
        chkEstacionamento.setSelected(false);
        chkAr.setSelected(false);
        txtDescricao.setText("");
        lblAvaliacao.setText(" ");
        lista.clearSelection();
        btnSalvar.setText("Adicionar quarto");
        txtNome.requestFocus();
    }

    public void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem);
    }

    public boolean confirmar(String pergunta) {
        return JOptionPane.showConfirmDialog(this, pergunta, "Confirmação",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // ---------- o Controller escuta ----------

    /** Executa a ação sempre que algum filtro mudar. */
    public void addFiltroListener(Runnable acao) {
        txtBusca.getDocument().addDocumentListener(new OuvinteTexto(acao));
        cbFiltroTipo.addActionListener(e -> acao.run());
        cbOrdem.addActionListener(e -> acao.run());
        slPrecoMax.addChangeListener(e -> acao.run());
    }

    /** Executa a ação quando o usuário escolhe um quarto na lista. */
    public void addSelecaoListener(Runnable acao) {
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                acao.run();
            }
        });
    }

    public void addNovoListener(ActionListener l) { btnNovo.addActionListener(l); }
    public void addSalvarListener(ActionListener l) { btnSalvar.addActionListener(l); }
    public void addExcluirListener(ActionListener l) { btnExcluir.addActionListener(l); }
}

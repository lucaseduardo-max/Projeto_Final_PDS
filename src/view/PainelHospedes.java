package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.text.ParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;

import model.Hospede;

/** Aba de hóspedes: formulário com máscaras em cima e tabela embaixo. */
public class PainelHospedes extends JPanel {

    private static final long serialVersionUID = 1L;

    private JTextField txtNome;
    private JFormattedTextField ftxtCpf;
    private JFormattedTextField ftxtTelefone;
    private JTextField txtEmail;
    private JComboBox<String> cbNacionalidade;
    private JCheckBox chkPet;
    private JTextField txtBusca;
    private JButton btnNovo;
    private JButton btnSalvar;
    private JButton btnExcluir;
    private JLabel lblTotal;
    private JTable table;
    private HospedeTableModel tableModel;

    public PainelHospedes() {
        setLayout(new BorderLayout(0, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel norte = new JPanel(new BorderLayout(0, 8));

        JPanel form = new JPanel(new GridLayout(0, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Dados do hóspede"));
        txtNome = new JTextField();
        ftxtCpf = criarCampoComMascara("###.###.###-##");
        ftxtTelefone = criarCampoComMascara("(##) #####-####");
        txtEmail = new JTextField();
        cbNacionalidade = new JComboBox<>(new String[] {
            "Brasil", "Argentina", "Uruguai", "Paraguai", "Chile", "Outra" });
        chkPet = new JCheckBox("Viaja com pet");

        form.add(new JLabel("Nome:"));
        form.add(txtNome);
        form.add(new JLabel("CPF:"));
        form.add(ftxtCpf);
        form.add(new JLabel("Telefone:"));
        form.add(ftxtTelefone);
        form.add(new JLabel("E-mail:"));
        form.add(txtEmail);
        form.add(new JLabel("Nacionalidade:"));
        form.add(cbNacionalidade);
        form.add(new JLabel(""));
        form.add(chkPet);
        norte.add(form, BorderLayout.CENTER);

        JPanel barra = new JPanel(new BorderLayout());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnNovo = new JButton("Novo");
        btnSalvar = new JButton("Adicionar hóspede");
        btnExcluir = new JButton("Excluir");
        botoes.add(btnNovo);
        botoes.add(btnSalvar);
        botoes.add(btnExcluir);
        barra.add(botoes, BorderLayout.WEST);
        JPanel busca = new JPanel(new BorderLayout(6, 0));
        busca.add(new JLabel("Buscar:"), BorderLayout.WEST);
        txtBusca = new JTextField(18);
        busca.add(txtBusca, BorderLayout.CENTER);
        barra.add(busca, BorderLayout.EAST);
        norte.add(barra, BorderLayout.SOUTH);

        add(norte, BorderLayout.NORTH);

        // Tabela vazia até o Controller entregar o TableModel
        table = new JTable(new DefaultTableModel());
        table.setAutoCreateRowSorter(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(Color.LIGHT_GRAY);
        add(new JScrollPane(table), BorderLayout.CENTER);

        lblTotal = new JLabel("0 hóspede(s)");
        add(lblTotal, BorderLayout.SOUTH);
    }

    /** Campo de texto que só aceita números no formato da máscara (ex.: ###.###.###-##). */
    private static JFormattedTextField criarCampoComMascara(String mascara) {
        try {
            MaskFormatter formatador = new MaskFormatter(mascara);
            formatador.setPlaceholderCharacter('_');
            return new JFormattedTextField(formatador);
        } catch (ParseException e) {
            return new JFormattedTextField();
        }
    }

    // ---------- tabela ----------

    public void setTableModel(HospedeTableModel model) {
        this.tableModel = model;
        table.setModel(model);
        int[] larguras = { 160, 110, 120, 190, 100, 40, 60 };
        for (int i = 0; i < larguras.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(larguras[i]);
        }
    }

    public void setLista(List<Hospede> lista) {
        tableModel.setLista(lista);
    }

    /** @return o hóspede da linha escolhida (mesmo com a tabela ordenada) ou null */
    public Hospede getHospedeSelecionado() {
        int linhaNaTela = table.getSelectedRow();
        if (linhaNaTela < 0) {
            return null;
        }
        return tableModel.getHospede(table.convertRowIndexToModel(linhaNaTela));
    }

    public void setTotal(int exibidos, int total) {
        lblTotal.setText(exibidos == total
                ? total + " hóspede(s)"
                : exibidos + " de " + total + " hóspede(s)");
    }

    // ---------- leitura do formulário ----------

    public String getNome() { return txtNome.getText().trim(); }
    /** Vem com a máscara (ex.: "123.456.___-__"): o Controller extrai os números. */
    public String getCpf() { return ftxtCpf.getText(); }
    public String getTelefone() { return ftxtTelefone.getText(); }
    public String getEmail() { return txtEmail.getText().trim(); }
    public String getNacionalidade() { return (String) cbNacionalidade.getSelectedItem(); }
    public boolean isViajaComPet() { return chkPet.isSelected(); }
    public String getBusca() { return txtBusca.getText(); }

    // ---------- ações da tela ----------

    public void preencherFormulario(Hospede h) {
        txtNome.setText(h.getNome());
        ftxtCpf.setValue(h.getCpf());
        ftxtTelefone.setValue(h.getTelefone());
        txtEmail.setText(h.getEmail());
        cbNacionalidade.setSelectedItem(h.getNacionalidade());
        chkPet.setSelected(h.isViajaComPet());
        btnSalvar.setText("Salvar alterações");
    }

    public void limparFormulario() {
        txtNome.setText("");
        ftxtCpf.setValue(null);
        ftxtTelefone.setValue(null);
        txtEmail.setText("");
        cbNacionalidade.setSelectedIndex(0);
        chkPet.setSelected(false);
        table.clearSelection();
        btnSalvar.setText("Adicionar hóspede");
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

    public void addBuscaListener(Runnable acao) {
        txtBusca.getDocument().addDocumentListener(new OuvinteTexto(acao));
    }

    public void addSelecaoListener(Runnable acao) {
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                acao.run();
            }
        });
    }

    public void addNovoListener(ActionListener l) { btnNovo.addActionListener(l); }
    public void addSalvarListener(ActionListener l) { btnSalvar.addActionListener(l); }
    public void addExcluirListener(ActionListener l) { btnExcluir.addActionListener(l); }
}

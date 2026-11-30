package view;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Avisa (executa um Runnable) a cada letra digitada em um campo de texto. */
public class OuvinteTexto implements DocumentListener {

    private final Runnable acao;

    public OuvinteTexto(Runnable acao) {
        this.acao = acao;
    }

    @Override
    public void insertUpdate(DocumentEvent e) { acao.run(); }

    @Override
    public void removeUpdate(DocumentEvent e) { acao.run(); }

    @Override
    public void changedUpdate(DocumentEvent e) { acao.run(); }
}

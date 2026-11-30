package controller;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

import model.Hospede;
import model.HospedeRepositorio;
import model.Quarto;
import model.QuartoRepositorio;
import model.Reserva;
import model.ReservaRepositorio;
import util.Formato;
import util.RelatorioReservas;
import view.PainelReservas;
import view.ReservaTableModel;

public class ReservaController {

    private final PainelReservas view;
    private final ReservaRepositorio repositorio;
    private final HospedeRepositorio hospedes;
    private final QuartoRepositorio quartos;
    private final ReservaTableModel tableModel;

    public ReservaController(PainelReservas view, ReservaRepositorio repositorio,
                             HospedeRepositorio hospedes, QuartoRepositorio quartos) {
        this.view = view;
        this.repositorio = repositorio;
        this.hospedes = hospedes;
        this.quartos = quartos;
        this.tableModel = new ReservaTableModel(repositorio);

        view.setTableModel(tableModel);

        view.addQuartoSelecionadoListener(e -> mostrarInfoDoQuarto());
        view.addSimularListener(e -> simular());
        view.addReservarListener(e -> reservar());
        view.addLimparListener(e -> {
            view.limparFormulario();
            mostrarInfoDoQuarto();
        });
        view.addCancelarListener(e -> cancelar());
        view.addAvaliarListener(e -> avaliar());
        view.addLimparCanceladasListener(e -> limparCanceladas());
        view.addLimparConcluidasListener(e -> limparConcluidas());
        view.addRelatorioListener(e -> gerarRelatorio());

        atualizar();
    }

    /** Recarrega os combos (podem ter hóspedes ou quartos novos) e a tabela. */
    public void atualizar() {
        view.setHospedes(hospedes.listar());
        view.setQuartos(quartos.listar());
        view.atualizarTabela();
        view.setTotal(repositorio.total());
        mostrarInfoDoQuarto();
    }

    private void mostrarInfoDoQuarto() {
        Quarto q = view.getQuartoSelecionado();
        if (q == null) {
            view.setResumo("Cadastre um quarto para poder fazer reservas.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append(q.getNome()).append("\n");
        sb.append(q.getTipo()).append(" em ").append(q.getCidade()).append("\n");
        sb.append("Diária: ").append(Formato.moeda(q.getDiaria())).append("\n");
        sb.append("Capacidade: até ").append(q.getCapacidade()).append(" hóspede(s)\n");
        sb.append("Comodidades: ").append(comodidades(q)).append("\n");
        sb.append("Avaliação: ").append(Formato.avaliacao(q.getMedia(), q.getQtdNotas())).append("\n");
        view.setResumo(sb.toString());
    }

    private String comodidades(Quarto q) {
        StringBuilder sb = new StringBuilder();
        if (q.isWifi()) sb.append("Wi-Fi, ");
        if (q.isCafe()) sb.append("café da manhã, ");
        if (q.isEstacionamento()) sb.append("estacionamento, ");
        if (q.isArCondicionado()) sb.append("ar-condicionado, ");
        return sb.length() == 0 ? "nenhuma" : sb.substring(0, sb.length() - 2);
    }

    private void simular() {
        Reserva r = montarReserva(false);
        if (r != null) {
            view.setResumo(descrever(r));
        }
    }

    private void reservar() {
        Reserva r = montarReserva(true);
        if (r == null) {
            return;
        }
        if (repositorio.temConflito(r.getQuarto(), r.getEntrada(), r.getSaida())) {
            view.mostrarMensagem("Este quarto já está reservado em parte desse período.");
            return;
        }
        repositorio.adicionar(r);
        view.atualizarTabela();
        view.setTotal(repositorio.total());
        view.setResumo(descrever(r));
        view.mostrarMensagem("Reserva confirmada!\nTotal: " + Formato.moeda(r.getTotal()));
        view.limparFormulario();
    }

    private void cancelar() {
        Reserva r = view.getReservaSelecionada();
        if (r == null) {
            view.mostrarMensagem("Escolha uma reserva na tabela para cancelar.");
            return;
        }
        if (!r.podeCancelar()) {
            view.mostrarMensagem("Só é possível cancelar reservas confirmadas, que ainda não começaram.");
            return;
        }
        if (!view.confirmar("Cancelar a reserva de " + r.getHospede().getNome() + "?")) {
            return;
        }
        r.cancelar();
        view.atualizarTabela();
    }

    private void avaliar() {
        Reserva r = view.getReservaSelecionada();
        if (r == null) {
            view.mostrarMensagem("Escolha uma reserva concluída na tabela para avaliar.");
            return;
        }
        if (r.isAvaliada()) {
            view.mostrarMensagem("Esta estadia já foi avaliada.");
            return;
        }
        if (!r.podeAvaliar()) {
            view.mostrarMensagem("Só é possível avaliar estadias concluídas.");
            return;
        }
        Integer nota = view.pedirNota();
        if (nota == null) {
            return;
        }
        r.getQuarto().avaliar(nota);
        r.marcarAvaliada();
        view.mostrarMensagem("Obrigado pela avaliação! O quarto agora está com "
                + Formato.avaliacao(r.getQuarto().getMedia(), r.getQuarto().getQtdNotas()) + ".");
        view.atualizarTabela();
    }

    private void limparCanceladas() {
        int removidas = repositorio.removerCanceladas();
        view.mostrarMensagem(removidas == 0
                ? "Não há reservas canceladas."
                : removidas + " reserva(s) cancelada(s) removida(s).");
        view.atualizarTabela();
        view.setTotal(repositorio.total());
    }

    private void limparConcluidas() {
        if (!view.confirmar("Remover da lista todas as reservas concluídas?\n"
                + "Elas deixam de contar na receita e no histórico de estadias dos hóspedes.")) {
            return;
        }
        int removidas = repositorio.removerConcluidas();
        view.mostrarMensagem(removidas == 0
                ? "Não há reservas concluídas."
                : removidas + " reserva(s) concluída(s) removida(s).");
        view.atualizarTabela();
        view.setTotal(repositorio.total());
    }

    private void gerarRelatorio() {
        if (repositorio.total() == 0) {
            view.mostrarMensagem("Não há reservas para gerar o relatório.");
            return;
        }
        File arquivo = view.escolherArquivoRelatorio();
        if (arquivo == null) {
            return;
        }
        try {
            RelatorioReservas.salvar(arquivo, repositorio.listar());
            view.mostrarMensagem("Relatório salvo em:\n" + arquivo.getAbsolutePath());
        } catch (IOException e) {
            view.mostrarMensagem("Não foi possível salvar o relatório: " + e.getMessage());
        }
    }

    /**
     * Lê o formulário e monta a reserva (sem guardá-la), validando tudo.
     * @return a reserva ou null (depois de avisar o usuário) se algo estiver errado
     */
    private Reserva montarReserva(boolean exigirDataFutura) {
        Hospede hospede = view.getHospedeSelecionado();
        if (hospede == null) {
            view.mostrarMensagem("Cadastre um hóspede primeiro.");
            return null;
        }
        Quarto quarto = view.getQuartoSelecionado();
        if (quarto == null) {
            view.mostrarMensagem("Cadastre um quarto primeiro.");
            return null;
        }
        LocalDate entrada = view.getEntrada();
        LocalDate saida = view.getSaida();
        if (!saida.isAfter(entrada)) {
            view.mostrarMensagem("A data de saída deve ser depois da data de entrada.");
            return null;
        }
        if (exigirDataFutura && entrada.isBefore(LocalDate.now())) {
            view.mostrarMensagem("A data de entrada não pode estar no passado.");
            return null;
        }
        if (view.getNumHospedes() > quarto.getCapacidade()) {
            view.mostrarMensagem("Este quarto comporta no máximo " + quarto.getCapacidade() + " hóspede(s).");
            return null;
        }
        return new Reserva(hospede, quarto, entrada, saida, view.getNumHospedes(), view.getPagamento());
    }

    /** Monta o texto do resumo, como uma nota fiscal. */
    private String descrever(Reserva r) {
        StringBuilder sb = new StringBuilder();
        sb.append("Hóspede: ").append(r.getHospede().getNome()).append("\n");
        sb.append("Quarto:  ").append(r.getQuarto().getNome()).append("\n");
        sb.append("Período: ").append(Formato.data(r.getEntrada())).append(" a ")
                .append(Formato.data(r.getSaida())).append("\n\n");
        sb.append(linha("Diárias (" + r.getNoites() + " x " + Formato.moeda(r.getQuarto().getDiaria()) + ")",
                r.getSubtotal()));
        if (r.getDescontoSemanal() > 0) {
            sb.append(linha("Desconto " + Reserva.NOITES_PARA_DESCONTO + "+ noites (-"
                    + porcento(Reserva.DESCONTO_SEMANAL) + "%)", -r.getDescontoSemanal()));
        }
        sb.append(linha("Taxa de serviço (" + porcento(Reserva.TAXA_SERVICO) + "%)", r.getTaxaServico()));
        if (r.getDescontoPagamento() > 0) {
            sb.append(linha("Desconto " + r.getPagamento() + " (-"
                    + porcento(r.getPagamento().getDesconto()) + "%)", -r.getDescontoPagamento()));
        }
        sb.append("--------------------------------------------------\n");
        sb.append(linha("TOTAL", r.getTotal()));
        return sb.toString();
    }

    private String linha(String rotulo, double valor) {
        String texto = valor < 0 ? "-" + Formato.moeda(-valor) : Formato.moeda(valor);
        return String.format("%-36s %13s%n", rotulo, texto);
    }

    private int porcento(double fracao) {
        return (int) Math.round(fracao * 100);
    }
}
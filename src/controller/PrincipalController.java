package controller;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;

import model.HospedeRepositorio;
import model.QuartoRepositorio;
import model.Reserva;
import model.ReservaRepositorio;
import util.ArquivoDados;
import util.Formato;
import view.PainelInicio;
import view.PrincipalView;

public class PrincipalController {

    private final PrincipalView view;
    private final QuartoController quartoController;
    private final HospedeController hospedeController;
    private final ReservaController reservaController;
    private final QuartoRepositorio quartos;
    private final HospedeRepositorio hospedes;
    private final ReservaRepositorio reservas;

    public PrincipalController(PrincipalView view, QuartoController quartoController,
                               HospedeController hospedeController, ReservaController reservaController,
                               QuartoRepositorio quartos, HospedeRepositorio hospedes,
                               ReservaRepositorio reservas) {
        this.view = view;
        this.quartoController = quartoController;
        this.hospedeController = hospedeController;
        this.reservaController = reservaController;
        this.quartos = quartos;
        this.hospedes = hospedes;
        this.reservas = reservas;

        // cada vez que o usuário troca de aba, a aba que abriu é atualizada
        view.addAbaListener(e -> atualizarAbaAtual());
        view.addSalvarListener(e -> salvar());
        view.addCarregarListener(e -> carregar());
        view.addSairListener(e -> System.exit(0));
        view.addSobreListener(e -> view.mostrarMensagem("Sobre",
                "Hotel Hospedagens\nSistema de reservas feito em Java (Swing + MVC)."));

        atualizarInicio();
    }

    private void atualizarAbaAtual() {
        switch (view.getAbaSelecionada()) {
            case PrincipalView.ABA_INICIO: atualizarInicio(); break;
            case PrincipalView.ABA_QUARTOS: quartoController.atualizar(); break;
            case PrincipalView.ABA_HOSPEDES: hospedeController.atualizar(); break;
            case PrincipalView.ABA_RESERVAS: reservaController.atualizar(); break;
            default: break;
        }
    }

    private void atualizarInicio() {
        PainelInicio inicio = view.getPainelInicio();
        inicio.setNumeros(quartos.total(), hospedes.total(), reservas.contarAtivas(),
                Formato.moeda(reservas.receitaTotal()));
        inicio.setOcupacao(reservas.quartosOcupados(LocalDate.now()), quartos.total());

        StringBuilder sb = new StringBuilder();
        for (Reserva r : reservas.proximasChegadas(8)) {
            sb.append(Formato.data(r.getEntrada())).append("   ")
                    .append(r.getHospede().getNome()).append("  ->  ")
                    .append(r.getQuarto().getNome()).append("  (")
                    .append(r.getNoites()).append(" noite(s))\n");
        }
        inicio.setChegadas(sb.length() == 0 ? "Nenhuma chegada prevista." : sb.toString());
    }

    private void salvar() {
        File arquivo = ArquivoDados.arquivoPadrao();
        try {
            ArquivoDados.salvar(arquivo, quartos, hospedes, reservas);
            view.setStatus("Dados salvos em " + arquivo.getAbsolutePath());
        } catch (IOException e) {
            view.mostrarErro("Não foi possível salvar: " + e.getMessage());
        }
    }

    private void carregar() {
        File arquivo = ArquivoDados.arquivoPadrao();
        if (!arquivo.exists()) {
            view.mostrarErro("Ainda não existe um arquivo salvo em:\n" + arquivo.getAbsolutePath());
            return;
        }
        try {
            ArquivoDados.carregar(arquivo, quartos, hospedes, reservas);
        } catch (IOException e) {
            view.mostrarErro("Não foi possível carregar: " + e.getMessage());
            return;
        }
        quartoController.reiniciar();
        hospedeController.reiniciar();
        reservaController.atualizar();
        atualizarInicio();
        view.setStatus("Dados carregados de " + arquivo.getAbsolutePath());
    }
}

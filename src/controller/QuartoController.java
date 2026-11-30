package controller;

import java.util.List;

import model.Quarto;
import model.QuartoRepositorio;
import model.ReservaRepositorio;
import view.PainelQuartos;

public class QuartoController {

    private final PainelQuartos view;
    private final QuartoRepositorio repositorio;
    private final ReservaRepositorio reservas;

    /** Guarda quem está sendo editado (null = estamos criando um quarto novo). */
    private Quarto emEdicao;

    public QuartoController(PainelQuartos view, QuartoRepositorio repositorio, ReservaRepositorio reservas) {
        this.view = view;
        this.repositorio = repositorio;
        this.reservas = reservas;

        view.addFiltroListener(this::atualizar);
        view.addSelecaoListener(this::aoSelecionar);
        view.addNovoListener(e -> novo());
        view.addSalvarListener(e -> salvar());
        view.addExcluirListener(e -> excluir());

        atualizar();
    }

    /** Refaz a lista de acordo com os filtros da tela. */
    public void atualizar() {
        List<Quarto> resultado = repositorio.buscar(view.getBusca(), view.getFiltroTipo(),
                view.getPrecoMaximo(), view.getOrdem());
        view.setQuartos(resultado);
        view.setContagem(resultado.size(), repositorio.total());
    }

    /** Depois de carregar um arquivo os objetos antigos não existem mais: recomeça do zero. */
    public void reiniciar() {
        novo();
        atualizar();
    }

    private void aoSelecionar() {
        Quarto escolhido = view.getQuartoSelecionado();
        if (escolhido != null) {
            emEdicao = escolhido;
            view.preencherFormulario(escolhido);
        }
    }

    private void novo() {
        emEdicao = null;
        view.limparFormulario();
    }

    private void salvar() {
        if (view.getNome().isEmpty() || view.getCidade().isEmpty()) {
            view.mostrarMensagem("Preencha o nome e a cidade do quarto.");
            return;
        }

        if (emEdicao == null) {
            repositorio.adicionar(new Quarto(view.getNome(), view.getCidade(), view.getTipo(),
                    view.getDiaria(), view.getCapacidade(), view.getDescricao(), view.isWifi(),
                    view.isCafe(), view.isEstacionamento(), view.isArCondicionado()));
        } else {
            emEdicao.setNome(view.getNome());
            emEdicao.setCidade(view.getCidade());
            emEdicao.setTipo(view.getTipo());
            emEdicao.setDiaria(view.getDiaria());
            emEdicao.setCapacidade(view.getCapacidade());
            emEdicao.setDescricao(view.getDescricao());
            emEdicao.setWifi(view.isWifi());
            emEdicao.setCafe(view.isCafe());
            emEdicao.setEstacionamento(view.isEstacionamento());
            emEdicao.setArCondicionado(view.isArCondicionado());
        }

        novo();
        atualizar();
    }

    private void excluir() {
        if (emEdicao == null) {
            view.mostrarMensagem("Escolha um quarto na lista para excluir.");
            return;
        }
        if (reservas.quartoTemReservaAtiva(emEdicao)) {
            view.mostrarMensagem("Este quarto tem reservas ativas. Cancele as reservas antes de excluí-lo.");
            return;
        }
        if (!view.confirmar("Excluir o quarto \"" + emEdicao.getNome() + "\"?")) {
            return;
        }
        reservas.removerCanceladasDoQuarto(emEdicao);
        repositorio.remover(emEdicao);
        novo();
        atualizar();
    }
}

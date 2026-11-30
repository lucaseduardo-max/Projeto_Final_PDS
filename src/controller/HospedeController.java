package controller;

import java.util.List;

import model.Hospede;
import model.HospedeRepositorio;
import model.ReservaRepositorio;
import util.Formato;
import view.HospedeTableModel;
import view.PainelHospedes;

public class HospedeController {

    private final PainelHospedes view;
    private final HospedeRepositorio repositorio;
    private final ReservaRepositorio reservas;
    private final HospedeTableModel tableModel;

    /** Guarda quem está sendo editado (null = estamos cadastrando um hóspede novo). */
    private Hospede emEdicao;

    public HospedeController(PainelHospedes view, HospedeRepositorio repositorio, ReservaRepositorio reservas) {
        this.view = view;
        this.repositorio = repositorio;
        this.reservas = reservas;
        this.tableModel = new HospedeTableModel(reservas);

        view.setTableModel(tableModel);

        view.addBuscaListener(this::atualizar);
        view.addSelecaoListener(this::aoSelecionar);
        view.addNovoListener(e -> novo());
        view.addSalvarListener(e -> salvar());
        view.addExcluirListener(e -> excluir());

        atualizar();
    }

    /** Refaz a tabela de acordo com a busca (também atualiza o nível de fidelidade). */
    public void atualizar() {
        List<Hospede> resultado = repositorio.buscar(view.getBusca());
        view.setLista(resultado);
        view.setTotal(resultado.size(), repositorio.total());
    }

    public void reiniciar() {
        novo();
        atualizar();
    }

    private void aoSelecionar() {
        Hospede escolhido = view.getHospedeSelecionado();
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
        if (view.getNome().isEmpty()) {
            view.mostrarMensagem("Preencha o nome do hóspede.");
            return;
        }
        String digitosCpf = Formato.soDigitos(view.getCpf());
        if (digitosCpf.length() != 11) {
            view.mostrarMensagem("CPF incompleto. Digite os 11 números.");
            return;
        }
        String cpf = Formato.cpf(digitosCpf);
        if (repositorio.existeCpf(cpf, emEdicao)) {
            view.mostrarMensagem("Já existe um hóspede com este CPF.");
            return;
        }
        String digitosTelefone = Formato.soDigitos(view.getTelefone());
        if (digitosTelefone.length() != 11) {
            view.mostrarMensagem("Telefone incompleto. Digite o DDD e os 9 números.");
            return;
        }
        String telefone = Formato.telefone(digitosTelefone);
        if (!emailValido(view.getEmail())) {
            view.mostrarMensagem("Informe um e-mail válido (exemplo: nome@email.com).");
            return;
        }

        if (emEdicao == null) {
            repositorio.adicionar(new Hospede(view.getNome(), cpf, telefone, view.getEmail(),
                    view.getNacionalidade(), view.isViajaComPet()));
        } else {
            emEdicao.setNome(view.getNome());
            emEdicao.setCpf(cpf);
            emEdicao.setTelefone(telefone);
            emEdicao.setEmail(view.getEmail());
            emEdicao.setNacionalidade(view.getNacionalidade());
            emEdicao.setViajaComPet(view.isViajaComPet());
        }

        novo();
        atualizar();
    }

    private void excluir() {
        if (emEdicao == null) {
            view.mostrarMensagem("Escolha um hóspede na tabela para excluir.");
            return;
        }
        if (reservas.hospedeTemReservaAtiva(emEdicao)) {
            view.mostrarMensagem("Este hóspede tem reservas ativas. Cancele as reservas antes de excluí-lo.");
            return;
        }
        if (!view.confirmar("Excluir o hóspede \"" + emEdicao.getNome() + "\"?")) {
            return;
        }
        reservas.removerCanceladasDoHospede(emEdicao);
        repositorio.remover(emEdicao);
        novo();
        atualizar();
    }

    private boolean emailValido(String email) {
        int arroba = email.indexOf('@');
        return arroba > 0 && email.indexOf('.', arroba) > arroba + 1 && !email.endsWith(".");
    }
}

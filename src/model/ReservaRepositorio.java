package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

/** Guarda a lista de reservas e responde as perguntas sobre elas. */
public class ReservaRepositorio {

    private final List<Reserva> reservas = new ArrayList<>();

    public void adicionar(Reserva reserva) {
        reservas.add(reserva);
    }

    public List<Reserva> listar() {
        return Collections.unmodifiableList(reservas);
    }

    public int total() {
        return reservas.size();
    }

    /** @return true se o quarto já está ocupado em algum dia desse período (cancelada não conta) */
    public boolean temConflito(Quarto quarto, LocalDate entrada, LocalDate saida) {
        for (Reserva r : reservas) {
            if (r.conflitaCom(quarto, entrada, saida)) {
                return true;
            }
        }
        return false;
    }

    /** Reservas que impedem apagar um quarto (as canceladas não impedem). */
    public boolean quartoTemReservaAtiva(Quarto quarto) {
        for (Reserva r : reservas) {
            if (r.getQuarto() == quarto && !r.isCancelada()) {
                return true;
            }
        }
        return false;
    }

    public boolean hospedeTemReservaAtiva(Hospede hospede) {
        for (Reserva r : reservas) {
            if (r.getHospede() == hospede && !r.isCancelada()) {
                return true;
            }
        }
        return false;
    }

    /** Apaga as reservas canceladas de um quarto (para poder apagar o quarto). */
    public void removerCanceladasDoQuarto(Quarto quarto) {
        removerSe(quarto, null);
    }

    public void removerCanceladasDoHospede(Hospede hospede) {
        removerSe(null, hospede);
    }

    private void removerSe(Quarto quarto, Hospede hospede) {
        Iterator<Reserva> it = reservas.iterator();
        while (it.hasNext()) {
            Reserva r = it.next();
            boolean doQuarto = quarto != null && r.getQuarto() == quarto;
            boolean doHospede = hospede != null && r.getHospede() == hospede;
            if (r.isCancelada() && (doQuarto || doHospede)) {
                it.remove();
            }
        }
    }

    /** @return quantas reservas canceladas foram apagadas */
    public int removerCanceladas() {
        int antes = reservas.size();
        Iterator<Reserva> it = reservas.iterator();
        while (it.hasNext()) {
            if (it.next().isCancelada()) {
                it.remove();
            }
        }
        return antes - reservas.size();
    }

    /** @return quantas reservas concluídas (que já ocorreram) foram apagadas */
    public int removerConcluidas() {
        int antes = reservas.size();
        Iterator<Reserva> it = reservas.iterator();
        while (it.hasNext()) {
            if (it.next().getStatus() == StatusReserva.CONCLUIDA) {
                it.remove();
            }
        }
        return antes - reservas.size();
    }

    // ---------- números do painel inicial ----------

    /** Quantas estadias (reservas não canceladas) o hóspede tem: define o nível de fidelidade. */
    public int contarEstadias(Hospede hospede) {
        int n = 0;
        for (Reserva r : reservas) {
            if (r.getHospede() == hospede && !r.isCancelada()) {
                n++;
            }
        }
        return n;
    }

    /** Reservas confirmadas ou em andamento. */
    public int contarAtivas() {
        int n = 0;
        for (Reserva r : reservas) {
            StatusReserva s = r.getStatus();
            if (s == StatusReserva.CONFIRMADA || s == StatusReserva.EM_ANDAMENTO) {
                n++;
            }
        }
        return n;
    }

    /** Soma do total de todas as reservas não canceladas. */
    public double receitaTotal() {
        double soma = 0;
        for (Reserva r : reservas) {
            if (!r.isCancelada()) {
                soma += r.getTotal();
            }
        }
        return soma;
    }

    /** Quantos quartos diferentes estão ocupados nesse dia. */
    public int quartosOcupados(LocalDate dia) {
        Set<Quarto> ocupados = new HashSet<>();
        for (Reserva r : reservas) {
            if (r.ocupa(dia)) {
                ocupados.add(r.getQuarto());
            }
        }
        return ocupados.size();
    }

    /** As próximas reservas confirmadas, da mais próxima para a mais distante. */
    public List<Reserva> proximasChegadas(int limite) {
        List<Reserva> futuras = new ArrayList<>();
        for (Reserva r : reservas) {
            if (r.getStatus() == StatusReserva.CONFIRMADA) {
                futuras.add(r);
            }
        }
        futuras.sort((a, b) -> a.getEntrada().compareTo(b.getEntrada()));
        return futuras.size() > limite ? futuras.subList(0, limite) : futuras;
    }

    public void substituirPor(ReservaRepositorio outro) {
        reservas.clear();
        reservas.addAll(outro.reservas);
    }
}
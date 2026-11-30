package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reserva {

    public static final int NOITES_PARA_DESCONTO = 7;
    public static final double DESCONTO_SEMANAL = 0.10;
    public static final double TAXA_SERVICO = 0.08;

    private final Hospede hospede;
    private final Quarto quarto;
    private final LocalDate entrada;
    private final LocalDate saida;
    private final int numHospedes;
    private final FormaPagamento pagamento;
    private boolean cancelada;
    private boolean avaliada;

    public Reserva(Hospede hospede, Quarto quarto, LocalDate entrada, LocalDate saida,
                   int numHospedes, FormaPagamento pagamento) {
        this.hospede = hospede;
        this.quarto = quarto;
        this.entrada = entrada;
        this.saida = saida;
        this.numHospedes = numHospedes;
        this.pagamento = pagamento;
    }

    public Hospede getHospede() { return hospede; }
    public Quarto getQuarto() { return quarto; }
    public LocalDate getEntrada() { return entrada; }
    public LocalDate getSaida() { return saida; }
    public int getNumHospedes() { return numHospedes; }
    public FormaPagamento getPagamento() { return pagamento; }
    public boolean isCancelada() { return cancelada; }
    public boolean isAvaliada() { return avaliada; }

    // ---------- regras de preço ----------

    public int getNoites() {
        return (int) ChronoUnit.DAYS.between(entrada, saida);
    }

    /** Noites x diária. */
    public double getSubtotal() {
        return getNoites() * quarto.getDiaria();
    }

    /** 10% de desconto para estadias de 7 noites ou mais. */
    public double getDescontoSemanal() {
        return getNoites() >= NOITES_PARA_DESCONTO ? getSubtotal() * DESCONTO_SEMANAL : 0;
    }

    /** Valor sobre o qual incidem a taxa e o desconto do pagamento. */
    public double getBase() {
        return getSubtotal() - getDescontoSemanal();
    }

    public double getTaxaServico() {
        return getBase() * TAXA_SERVICO;
    }

    public double getDescontoPagamento() {
        return getBase() * pagamento.getDesconto();
    }

    public double getTotal() {
        return getBase() + getTaxaServico() - getDescontoPagamento();
    }

    // ---------- situação da reserva ----------

    public StatusReserva getStatus(LocalDate hoje) {
        if (cancelada) return StatusReserva.CANCELADA;
        if (hoje.isBefore(entrada)) return StatusReserva.CONFIRMADA;
        if (!hoje.isBefore(saida)) return StatusReserva.CONCLUIDA;
        return StatusReserva.EM_ANDAMENTO;
    }

    public StatusReserva getStatus() {
        return getStatus(LocalDate.now());
    }

    /** Só dá para cancelar uma reserva que ainda não começou. */
    public boolean podeCancelar() {
        return getStatus() == StatusReserva.CONFIRMADA;
    }

    /** Só dá para avaliar uma estadia concluída, e uma vez só. */
    public boolean podeAvaliar() {
        return getStatus() == StatusReserva.CONCLUIDA && !avaliada;
    }

    public void cancelar() { cancelada = true; }
    public void marcarAvaliada() { avaliada = true; }

    /** Usado só ao carregar o arquivo salvo. */
    public void restaurarSituacao(boolean cancelada, boolean avaliada) {
        this.cancelada = cancelada;
        this.avaliada = avaliada;
    }

    /** O quarto está ocupado por esta reserva nesse dia? (o dia da saída já está livre) */
    public boolean ocupa(LocalDate dia) {
        return !cancelada && !dia.isBefore(entrada) && dia.isBefore(saida);
    }

    public boolean conflitaCom(Quarto outro, LocalDate novaEntrada, LocalDate novaSaida) {
        return !cancelada && quarto == outro
                && entrada.isBefore(novaSaida)
                && novaEntrada.isBefore(saida);
    }
}

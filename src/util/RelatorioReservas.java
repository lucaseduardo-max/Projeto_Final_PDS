package util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

import model.Reserva;
import model.StatusReserva;

/** Monta e salva o relatório de reservas em um arquivo .txt. */
public class RelatorioReservas {

    private static final String SEPARADOR = "==================================================";

    public static void salvar(java.io.File arquivo, List<Reserva> reservas) throws IOException {
        Files.write(arquivo.toPath(), gerar(reservas).getBytes(StandardCharsets.UTF_8));
    }

    public static String gerar(List<Reserva> reservas) {
        StringBuilder sb = new StringBuilder();
        sb.append(SEPARADOR).append("\r\n");
        sb.append("HOTEL HOSPEDAGENS - RELATÓRIO DE RESERVAS\r\n");
        sb.append("Gerado em ").append(Formato.data(LocalDate.now())).append("\r\n");
        sb.append(SEPARADOR).append("\r\n\r\n");

        int numero = 1;
        double receita = 0;
        int[] porStatus = new int[StatusReserva.values().length];
        for (Reserva r : reservas) {
            StatusReserva status = r.getStatus();
            porStatus[status.ordinal()]++;
            if (!r.isCancelada()) {
                receita += r.getTotal();
            }
            sb.append("Reserva ").append(numero++).append("\r\n");
            sb.append("  Hóspede:    ").append(r.getHospede().getNome()).append("\r\n");
            sb.append("  Quarto:     ").append(r.getQuarto().getNome()).append(" - ")
                    .append(r.getQuarto().getCidade()).append("\r\n");
            sb.append("  Período:    ").append(Formato.data(r.getEntrada())).append(" a ")
                    .append(Formato.data(r.getSaida())).append(" (").append(r.getNoites())
                    .append(" noite(s))\r\n");
            sb.append("  Hóspedes:   ").append(r.getNumHospedes()).append("\r\n");
            sb.append("  Pagamento:  ").append(r.getPagamento()).append("\r\n");
            sb.append("  Total:      ").append(Formato.moeda(r.getTotal())).append("\r\n");
            sb.append("  Situação:   ").append(status).append("\r\n\r\n");
        }

        sb.append(SEPARADOR).append("\r\n");
        sb.append("RESUMO\r\n");
        sb.append("  Total de reservas: ").append(reservas.size()).append("\r\n");
        for (StatusReserva s : StatusReserva.values()) {
            sb.append("  ").append(s).append(": ").append(porStatus[s.ordinal()]).append("\r\n");
        }
        sb.append("  Receita (sem canceladas): ").append(Formato.moeda(receita)).append("\r\n");
        sb.append(SEPARADOR).append("\r\n");
        return sb.toString();
    }
}
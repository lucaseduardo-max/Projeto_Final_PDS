package util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

import model.FormaPagamento;
import model.Hospede;
import model.HospedeRepositorio;
import model.Quarto;
import model.QuartoRepositorio;
import model.Reserva;
import model.ReservaRepositorio;
import model.TipoQuarto;

/**
 * Salva e carrega os dados em um arquivo de texto (um registro por linha, campos separados por ";").
 * Linhas: Q = quarto, H = hóspede, R = reserva.
 */
public class ArquivoDados {

    public static File arquivoPadrao() {
        return new File(System.getProperty("user.home"), "hotel-hospedagens.dados");
    }

    public static void salvar(File arquivo, QuartoRepositorio quartos, HospedeRepositorio hospedes,
                              ReservaRepositorio reservas) throws IOException {
        try (BufferedWriter w = new BufferedWriter(new FileWriter(arquivo))) {
            for (Quarto q : quartos.listar()) {
                w.write(String.join(";", "Q", String.valueOf(q.getCodigo()), proteger(q.getNome()),
                        proteger(q.getCidade()), q.getTipo().name(), String.valueOf(q.getDiaria()),
                        String.valueOf(q.getCapacidade()), proteger(q.getDescricao()),
                        String.valueOf(q.isWifi()), String.valueOf(q.isCafe()),
                        String.valueOf(q.isEstacionamento()), String.valueOf(q.isArCondicionado()),
                        String.valueOf(q.getSomaNotas()), String.valueOf(q.getQtdNotas())));
                w.newLine();
            }
            for (Hospede h : hospedes.listar()) {
                w.write(String.join(";", "H", proteger(h.getNome()), h.getCpf(), h.getTelefone(),
                        proteger(h.getEmail()), proteger(h.getNacionalidade()),
                        String.valueOf(h.isViajaComPet())));
                w.newLine();
            }
            for (Reserva r : reservas.listar()) {
                w.write(String.join(";", "R", r.getHospede().getCpf(),
                        String.valueOf(r.getQuarto().getCodigo()), r.getEntrada().toString(),
                        r.getSaida().toString(), String.valueOf(r.getNumHospedes()),
                        r.getPagamento().name(), String.valueOf(r.isCancelada()),
                        String.valueOf(r.isAvaliada())));
                w.newLine();
            }
        }
    }

    /** Lê tudo para repositórios temporários e só substitui os de verdade se o arquivo estiver íntegro. */
    public static void carregar(File arquivo, QuartoRepositorio quartos, HospedeRepositorio hospedes,
                                ReservaRepositorio reservas) throws IOException {
        QuartoRepositorio novosQuartos = new QuartoRepositorio();
        HospedeRepositorio novosHospedes = new HospedeRepositorio();
        ReservaRepositorio novasReservas = new ReservaRepositorio();

        try (BufferedReader r = new BufferedReader(new FileReader(arquivo))) {
            String linha;
            while ((linha = r.readLine()) != null) {
                if (linha.trim().isEmpty()) {
                    continue;
                }
                String[] c = linha.split(";", -1);
                switch (c[0]) {
                    case "Q": {
                        Quarto q = new Quarto(desproteger(c[2]), desproteger(c[3]), TipoQuarto.valueOf(c[4]),
                                Double.parseDouble(c[5]), Integer.parseInt(c[6]), desproteger(c[7]),
                                Boolean.parseBoolean(c[8]), Boolean.parseBoolean(c[9]),
                                Boolean.parseBoolean(c[10]), Boolean.parseBoolean(c[11]));
                        q.restaurarAvaliacoes(Integer.parseInt(c[12]), Integer.parseInt(c[13]));
                        novosQuartos.adicionarComCodigo(q, Integer.parseInt(c[1]));
                        break;
                    }
                    case "H":
                        novosHospedes.adicionar(new Hospede(desproteger(c[1]), c[2], c[3],
                                desproteger(c[4]), desproteger(c[5]), Boolean.parseBoolean(c[6])));
                        break;
                    case "R": {
                        Hospede h = novosHospedes.buscarPorCpf(c[1]);
                        Quarto q = novosQuartos.buscarPorCodigo(Integer.parseInt(c[2]));
                        if (h == null || q == null) {
                            throw new IOException("Arquivo inválido: uma reserva aponta para hóspede ou quarto inexistente.");
                        }
                        Reserva reserva = new Reserva(h, q, LocalDate.parse(c[3]), LocalDate.parse(c[4]),
                                Integer.parseInt(c[5]), FormaPagamento.valueOf(c[6]));
                        reserva.restaurarSituacao(Boolean.parseBoolean(c[7]), Boolean.parseBoolean(c[8]));
                        novasReservas.adicionar(reserva);
                        break;
                    }
                    default:
                        throw new IOException("Arquivo inválido: linha desconhecida.");
                }
            }
        } catch (RuntimeException e) {
            // número ou data fora do formato, campo faltando etc.
            throw new IOException("Arquivo inválido ou corrompido.", e);
        }

        quartos.substituirPor(novosQuartos);
        hospedes.substituirPor(novosHospedes);
        reservas.substituirPor(novasReservas);
    }

    // ";" e quebras de linha dentro de um texto atrapalhariam o formato do arquivo

    private static String proteger(String texto) {
        return texto.replace("\\", "\\b").replace(";", "\\p").replace("\n", "\\n").replace("\r", "");
    }

    private static String desproteger(String texto) {
        return texto.replace("\\n", "\n").replace("\\p", ";").replace("\\b", "\\");
    }
}

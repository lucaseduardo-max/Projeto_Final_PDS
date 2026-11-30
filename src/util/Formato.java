package util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/** Funções de formatação e conversão usadas pelo Controller e pela View. */
public class Formato {

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    public static String moeda(double valor) {
        return MOEDA.format(valor);
    }

    public static String data(LocalDate data) {
        return DATA.format(data);
    }

    /** O JSpinner de datas trabalha com java.util.Date; o resto do sistema usa LocalDate. */
    public static LocalDate aLocalDate(Date data) {
        return data.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    public static Date aDate(LocalDate data) {
        return Date.from(data.atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

    /** Deixa só os números de um texto (útil para CPF e telefone com máscara). */
    public static String soDigitos(String texto) {
        return texto.replaceAll("\\D", "");
    }

    public static String cpf(String digitos) {
        return digitos.substring(0, 3) + "." + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-" + digitos.substring(9);
    }

    public static String telefone(String digitos) {
        return "(" + digitos.substring(0, 2) + ") " + digitos.substring(2, 7) + "-" + digitos.substring(7);
    }

    public static String avaliacao(double media, int quantidade) {
        if (quantidade == 0) {
            return "Sem avaliações";
        }
        return String.format("\u2605 %.1f (%d)", media, quantidade);
    }
}

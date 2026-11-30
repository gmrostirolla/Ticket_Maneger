package main.ui;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import main.GerenciadorEventos;
import main.Ingresso;

/** Formatação de valores para exibição na tela (só a interface usa). */
public final class Formatos {
    static final Locale BRASIL = Locale.of("pt", "BR");

    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatos() {
    }

    public static String data(LocalDate data) {
        return data == null ? "" : data.format(DATA);
    }

    public static String hora(LocalTime hora) {
        return hora == null ? "" : hora.format(HORA);
    }

    public static String dataHora(LocalDateTime dataHora) {
        return dataHora == null ? "" : dataHora.format(DATA_HORA);
    }

    /** O domínio guarda BigDecimal com várias casas; na tela sempre aparecem 2. */
    public static String dinheiro(BigDecimal valor) {
        return valor == null ? "" : NumberFormat.getCurrencyInstance(BRASIL).format(valor);
    }

    public static String percentual(double valor) {
        return String.format(BRASIL, "%.1f%%", valor);
    }

    /** Nome amigável da modalidade (o domínio usa o nome da classe). */
    public static String modalidade(Ingresso ingresso) {
        return modalidade(GerenciadorEventos.nomeModalidade(ingresso));
    }

    public static String modalidade(String nomeClasse) {
        return switch (nomeClasse) {
            case "MeiaEntrada" -> "Meia-entrada";
            default -> nomeClasse;
        };
    }
}

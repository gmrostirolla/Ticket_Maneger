package main;

import java.math.BigDecimal;

public abstract class Ingresso {

    protected String id;
    protected String participanteNome;
    protected String participanteCpf;
    protected String justificativa;

    public Ingresso(String id, String participanteNome, String participanteCpf, String justificativa) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Ingresso: identificador obrigatório.");
        }
        if (participanteNome == null || participanteNome.isBlank()) {
            throw new IllegalArgumentException("Ingresso " + id + ": nome do participante obrigatório.");
        }
        if (participanteCpf == null || !participanteCpf.matches("\\d{11}")) {
            throw new IllegalArgumentException(
                "Ingresso " + id + ": CPF deve conter exatamente 11 dígitos numéricos.");
        }

        this.id = id;
        this.participanteNome = participanteNome;
        this.participanteCpf = participanteCpf;
        this.justificativa = (justificativa == null) ? "" : justificativa;
    }

    public abstract BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento);

    public abstract boolean permiteEntradaAntecipada();

    public String getId() {
        return id;
    }

    public String getParticipanteNome() {
        return participanteNome;
    }

    public String getParticipanteCpf() {
        return participanteCpf;
    }

    public String getJustificativa() {
    return justificativa;
}
}

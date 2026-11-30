package main;

import java.math.BigDecimal;

public abstract class Ingresso {

    protected String id;
    protected String participanteNome;
    protected String participanteCpf;
    protected String justificativa;
    
    public Ingresso(String id, String participanteNome, String participanteCpf, String justificativa) {
        this.id = id;
        this.participanteNome = participanteNome;
        this.participanteCpf = participanteCpf;
        this.justificativa = justificativa;
    }

    public abstract BigDecimal calculaPreco(Evento evento, ModalidadeEvento modalidadeEvento);

    public abstract boolean permiteEntradaAntecipada();

    public String getId() {
        return id;
    }

    public String getParticipanteCpf() {
        return participanteCpf;
    }

    public String getJustificativa() {
    return justificativa;
}
}

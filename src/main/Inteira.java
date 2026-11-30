package main;

import java.math.BigDecimal;

public class Inteira extends Ingresso{


    public Inteira(String id, String participanteNome, String participanteCpf, String justificativa) {
        super(id, participanteNome, participanteCpf, justificativa);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase();
    }
}

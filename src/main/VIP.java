package main;

import java.math.BigDecimal;

public class VIP extends Ingresso {
    
    public VIP(String id, String participanteNome, String participanteCpf, String justificativa) {
        super(id, participanteNome, participanteCpf, justificativa);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return true;
    }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase().multiply(new BigDecimal("1.50"));
    }
}

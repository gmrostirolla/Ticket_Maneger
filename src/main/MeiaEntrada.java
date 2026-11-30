package main;

import java.math.BigDecimal;

public class MeiaEntrada extends Ingresso{
    
    public MeiaEntrada(String id, String participanteNome, String participanteCpf, String justificativa) {
        super(id, participanteNome, participanteCpf, justificativa);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public BigDecimal calculaPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase().multiply(new BigDecimal("0.50"));
    }
}

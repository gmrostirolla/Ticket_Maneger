package main;

import java.math.BigDecimal;

public class MeiaEntrada extends Ingresso{
    
    public MeiaEntrada(String id, String participanteNome, String participanteCpf, String justificativa) {
        super(id, participanteNome, participanteCpf, justificativa);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        // TODO Auto-generated method stub
        return false;
    }

    @Override
    public BigDecimal calculaPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        // TODO Auto-generated method stub
        return null;
    }
}

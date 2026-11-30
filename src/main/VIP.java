package main;

import java.math.BigDecimal;

public class VIP extends Ingresso {
    
    public VIP(String id, String participanteNome, String participanteCpf, String justificativa) {
        super(id, participanteNome, participanteCpf, justificativa);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        
        return false;
    }

    @Override
    public BigDecimal calculaPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        // 150% do preco-base:
        
        return null;
    }
}

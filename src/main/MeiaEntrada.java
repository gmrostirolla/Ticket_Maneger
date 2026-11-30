package main;

import java.math.BigDecimal;

public class MeiaEntrada extends Ingresso{
    
    public MeiaEntrada(String id, String participanteNome, String participanteCpf, String justificativa) {
        super(id, participanteNome, participanteCpf, justificativa);
        if (this.justificativa.isBlank()) {
            throw new IllegalArgumentException(
                "Ingresso " + id + ": meia-entrada exige justificativa (ex.: estudante, idoso).");
        }
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        return evento.getPrecoBase().multiply(new BigDecimal("0.50"));
    }
}

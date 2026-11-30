package main;

import java.math.BigDecimal;

public class Promocional extends Ingresso{
    
    public Promocional(String id, String participanteNome, String participanteCpf, String justificativa) {
        super(id, participanteNome, participanteCpf, justificativa);
    }

    @Override
    public boolean permiteEntradaAntecipada() {
        return false;
    }

    @Override
    public BigDecimal calcularPreco(Evento evento, ModalidadeEvento modalidadeEvento) {
        if (modalidadeEvento == null) {
            throw new IllegalArgumentException(
                "Ingresso promocional exige a configuração promocional do evento.");
        }
        BigDecimal desconto = new BigDecimal("100").subtract(BigDecimal.valueOf(
            modalidadeEvento.getDescontoPromocionalPercentual()));

        return (evento.getPrecoBase().multiply(desconto).divide(new BigDecimal("100")));
    }
}

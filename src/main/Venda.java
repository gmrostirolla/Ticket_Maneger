package main;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Venda {
    private String id;
    private Evento evento;
    private String comprador;
    private LocalDateTime dataHora;
    private List<Ingresso> ingressos;

    public Venda(String id, String comprador, LocalDateTime dataHora, List<Ingresso> ingressos, Evento evento) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Venda: identificador obrigatório.");
        }
        if (comprador == null || comprador.isBlank()) {
            throw new IllegalArgumentException("Venda " + id + ": nome do comprador obrigatório.");
        }
        if (dataHora == null) {
            throw new IllegalArgumentException("Venda " + id + ": data/hora obrigatória.");
        }
        if (evento == null) {
            throw new IllegalArgumentException("Venda " + id + ": evento obrigatório.");
        }

        this.id         = id;
        this.comprador  = comprador;
        this.dataHora   = dataHora;
        this.ingressos  = new ArrayList<>();
        this.evento     = evento;

        if (ingressos != null) {
            for (Ingresso ingresso : ingressos) {
                if (ingresso == null) {
                    throw new IllegalArgumentException("Venda " + id + ": ingresso nulo na lista.");
                }
                this.ingressos.add(ingresso);
            }
        }
    }

    public String getId() {
        return id;
    }

    public String getComprador() {
        return comprador;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public List<Ingresso> getIngressos() {
        return Collections.unmodifiableList(ingressos);
    }

    public Evento getEvento() {
        return evento;
    }

    public BigDecimal calcularValorTotal(ModalidadeEvento modalidadeEvento) {

        BigDecimal total = BigDecimal.ZERO;

        for (Ingresso ingresso : ingressos) {
            total = total.add(
                ingresso.calcularPreco(evento, modalidadeEvento)
            );
        }
        return total;
    }

    public void adicionarIngresso(Ingresso ingresso){
        if (ingresso == null) {
            throw new IllegalArgumentException("Venda " + id + ": ingresso nulo não pode ser adicionado.");
        }
        ingressos.add(ingresso);
    }

    @Override
    public String toString() {
        return "Venda [id=" + id + ", comprador=" + comprador + ", dataHora=" + dataHora + "]";
    }
}

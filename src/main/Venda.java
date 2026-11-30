package main;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class Venda {
    private String id;
    private Evento evento;
    private String comprador;
    private LocalDateTime dataHora;
    private List<Ingresso> ingressos;
    
    public Venda(String id, String comprador, LocalDateTime dataHora, List<Ingresso> ingressos, Evento evento) {        
        this.id         = id;
        this.comprador  = comprador;
        this.dataHora   = dataHora;
        this.ingressos  = ingressos;
        this.evento     = evento;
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
        return ingressos;
    }

    public Evento getEvento() {
        return evento;
    }

    public BigDecimal calcularValorTotal(ModalidadeEvento modalidadeEvento) {

        BigDecimal total = BigDecimal.ZERO;

        for (Ingresso ingresso : ingressos) {
            total = total.add(
                ingresso.calculaPreco(evento, modalidadeEvento)
            );
        }
        return total;
    }

    public void adicionarIngresso(Ingresso ingresso){
        ingressos.add(ingresso);
    }

    @Override
    public String toString() {
        return "Venda [id=" + id + ", comprador=" + comprador + ", dataHora=" + dataHora + "]";
    }
}

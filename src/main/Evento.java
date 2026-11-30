package main;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Evento {
    private String id;
    private String titulo;
    private String descricao;
    private LocalDate data;
    private String local;
    private int capacidade;
    private BigDecimal precoBase;
    private LocalTime horarioInicio;

    public Evento(String id, String titulo, String descricao, LocalDate data, 
    String local, int capacidade, BigDecimal precoBase, LocalTime horarioInicio) {
        
        this.id             = id;
        this.titulo         = titulo;
        this.descricao      = descricao;
        this.data           = data;
        this.local          = local;
        this.capacidade     = capacidade;
        this.precoBase      = precoBase;
        this.horarioInicio  = horarioInicio;
    }

    public String getID() {
        return id;
    }
    public LocalDate getData() {
        return data;
    }
    public int getCapacidade() {
        return capacidade;
    }
    public BigDecimal getPrecoBase() {
        return precoBase;
    }

    public boolean isPassado(){
        if (data.isBefore(LocalDate.now())){
            return true;
        }
        return false;
    }

    @Override
    public String toString() {
        return "Evento [id=" + id + ", titulo=" + titulo + ", descricao=" + descricao + "]";
    }
}

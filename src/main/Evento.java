package main;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public class Evento {
    private String ID;
    private String titulo;
    private String descricao;
    private LocalDate data;
    private String local;
    private int capacidade;
    private BigDecimal precoBase;
    private LocalTime horarioInicio;


    public String getID() {
        return ID;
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
}

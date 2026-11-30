package main;

public class ModalidadeEvento {
    private String eventoId;
    private int descontoPromocionalPercentual;
    private int limitePromocional;


    public ModalidadeEvento(String eventoId, int descontoPromocionalPercentual, int limitePromocional) {
        this.eventoId = eventoId;
        this.descontoPromocionalPercentual = descontoPromocionalPercentual;
        this.limitePromocional = limitePromocional;
    }
    
    public int getDescontoPromocionalPercentual() {
        return descontoPromocionalPercentual;
    }
    
    public int getLimitePromocional() {
        return limitePromocional;
    }

    public String getEventoId(){
        return eventoId;
    }
    
}

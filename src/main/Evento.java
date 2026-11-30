package main;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Evento: identificador obrigatório.");
        }
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Evento " + id + ": título obrigatório.");
        }
        if (descricao == null) {
            throw new IllegalArgumentException("Evento " + id + ": descrição não pode ser nula.");
        }
        if (data == null) {
            throw new IllegalArgumentException("Evento " + id + ": data obrigatória.");
        }
        if (local == null || local.isBlank()) {
            throw new IllegalArgumentException("Evento " + id + ": local obrigatório.");
        }
        if (capacidade <= 0) {
            throw new IllegalArgumentException("Evento " + id + ": capacidade deve ser maior que zero.");
        }
        if (precoBase == null || precoBase.signum() < 0) {
            throw new IllegalArgumentException("Evento " + id + ": preço-base inválido.");
        }
        if (horarioInicio == null) {
            throw new IllegalArgumentException("Evento " + id + ": horário de início obrigatório.");
        }

        this.id             = id;
        this.titulo         = titulo;
        this.descricao      = descricao;
        this.data           = data;
        this.local          = local;
        this.capacidade     = capacidade;
        this.precoBase      = precoBase;
        this.horarioInicio  = horarioInicio;
    }

    public String getId() {
        return id;
    }
    public String getTitulo() {
        return titulo;
    }
    public String getDescricao() {
        return descricao;
    }
    public LocalDate getData() {
        return data;
    }
    public String getLocal() {
        return local;
    }
    public int getCapacidade() {
        return capacidade;
    }
    public BigDecimal getPrecoBase() {
        return precoBase;
    }
    public LocalTime getHorarioInicio() {
        return horarioInicio;
    }

    public LocalDateTime getDataHoraInicio() {
        return LocalDateTime.of(data, horarioInicio);
    }

    public boolean isPassado(){
        return getDataHoraInicio().isBefore(LocalDateTime.now());
    }

    @Override
    public String toString() {
        return "Evento [id=" + id + ", titulo=" + titulo + ", descricao=" + descricao + "]";
    }
}

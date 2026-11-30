package main;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class GerenciadorEventos {
    private List<Evento> eventos;
    private List<ModalidadeEvento> modalidades;
    private List<Venda> vendas;

    public GerenciadorEventos(){
        this.eventos = new ArrayList<>();
        this.modalidades = new ArrayList<>();
        this.vendas = new ArrayList<>();
    }

    public void carregarDadosIniciais(){
        try {
        carregarEventos();
        carregarModalidades();
        carregarVendas();
        carregarIngressos();

        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar arquivos .CSV !", e);
        }
    }

    private void carregarEventos() throws IOException {
        try (Stream<String> linhas = Files.lines(Path.of("dados/eventos.csv"))) {

            this.eventos = linhas
                .skip(1)
                .map(linha -> linha.split(";", -1))
                .map(dados -> new Evento(
                    dados[0],
                    dados[1],
                    dados[2],
                    LocalDate.parse(dados[3]),
                    dados[4],
                    Integer.parseInt(dados[5]),
                    new BigDecimal(dados[6]),
                    LocalTime.parse(dados[7])
                ))
                .collect(Collectors.toCollection(ArrayList::new));
        }
    }

    private void carregarModalidades() throws IOException {
        try(Stream<String> linhas = Files.lines(Path.of("dados/modalidades_evento.csv"))) {

            this.modalidades = linhas
                .skip(1)
                .map(linha -> linha.split(";", -1))
                .map(dados -> new ModalidadeEvento(
                    dados[0],
                    Integer.parseInt(dados[1]),
                    Integer.parseInt(dados[2])
                ))
                .collect(Collectors.toCollection(ArrayList::new));
        }
    }

    private void carregarVendas() throws IOException {
    try (Stream<String> linhas = Files.lines(Path.of("dados/vendas.csv"))) {

        this.vendas = linhas
            .skip(1)
            .map(linha -> linha.split(";", -1))
            .map(dados -> {
                Evento eventoEncontrado = null;

                for (Evento evento : this.eventos) {
                    if (evento.getID().equals(dados[1])) {
                        eventoEncontrado = evento;
                        break;
                    }
                }

                if (eventoEncontrado == null) {
                    throw new IllegalArgumentException(
                        "Evento não localizado: " + dados[1]
                    );
                }

                return new Venda(
                    dados[0],
                    dados[2],
                    LocalDateTime.parse(dados[3]),
                    new ArrayList<>(),
                    eventoEncontrado
                );
            })
            .collect(Collectors.toCollection(ArrayList::new));
    }
}

    private void carregarIngressos () throws IOException {
        try(Stream<String> linhas = Files.lines(Path.of("dados/ingressos.csv"))) {

            linhas.skip(1)
                  .map(linha -> linha.split(";", -1))
                  .forEach(dados -> {
                        Ingresso ingresso;
                        switch (dados[2]) {
                            case "INTEIRA":
                                    ingresso = new Inteira(dados[0], dados[3], dados[4], dados[5]);   
                                break;
                            
                            case "VIP": 
                                    ingresso = new VIP(dados[0], dados[3], dados[4], dados[5]);   
                                break;
                            
                            case "MEIA_ENTRADA":
                                    ingresso = new MeiaEntrada(dados[0], dados[3], dados[4], dados[5]);   
                                break;
                            
                            case "PROMOCIONAL":
                                    ingresso = new Promocional(dados[0], dados[3], dados[4], dados[5]);   
                                break;
                            
                            default:
                                    throw new IllegalArgumentException("Modalidade invalida!");
                        }

                        boolean vendaEncontrada = false;

                        for(Venda venda : this.vendas){
                            if(venda.getId().equals(dados[1])) {
                                venda.adicionarIngresso(ingresso);
                                vendaEncontrada = true;
                                break;
                            }
                        }
                        if (!vendaEncontrada) {
                            throw new IllegalArgumentException("Venda nao localizada!");
                        }
                    });
        }
    }

    public void registrarVenda(Venda venda) {

        if (venda == null) {
            throw new IllegalArgumentException("Venda inválida.");
        }

        Evento evento = venda.getEvento();

        if (evento == null || !this.eventos.contains(evento)) {
            throw new IllegalArgumentException("Evento não localizado.");
        }

        if (evento.isPassado()) {
            throw new IllegalArgumentException(
                "Não foi possível registrar a venda: o evento já expirou."
            );
        }

        if (venda.getIngressos() == null || venda.getIngressos().isEmpty()) {
            throw new IllegalArgumentException(
                "Não foi possível registrar a venda: nenhum ingresso informado."
            );
        }

        int disponibilidade = consultarDisponibilidade(evento.getID());

        if (venda.getIngressos().size() > disponibilidade) {
            throw new IllegalArgumentException(
                "Ingressos insuficientes para este evento."
            );
        }

        ModalidadeEvento modalidadeEncontrada = null;

        for (ModalidadeEvento modalidade : this.modalidades) {
            if (modalidade.getEventoId().equals(evento.getID())) {
                modalidadeEncontrada = modalidade;
                break;
            }
        }

        if (modalidadeEncontrada == null) {
            throw new IllegalArgumentException(
                "Modalidade não localizada para o evento."
            );
        }

        int promocionaisExistentes = 0;

        for (Venda vendaExistente : this.vendas) {
            if (vendaExistente.getEvento().getID().equals(evento.getID())) {
                for (Ingresso ingresso : vendaExistente.getIngressos()) {
                    if (ingresso instanceof Promocional) {
                        promocionaisExistentes++;
                    }
                }
            }
        }

        int promocionaisNovos = 0;

        for (Ingresso ingresso : venda.getIngressos()) {
            if (ingresso instanceof Promocional) {
                promocionaisNovos++;
            }
        }

        if (promocionaisExistentes + promocionaisNovos >
                modalidadeEncontrada.getLimitePromocional()) {
            throw new IllegalArgumentException(
                "Limite de ingressos promocionais excedido."
            );
        }

        this.vendas.add(venda);
    }

    public int consultarDisponibilidade(String eventoId) {

        Evento eventoEncontrado = null;

        for (Evento evento : this.eventos) {
            if (evento.getID().equals(eventoId)) {
                eventoEncontrado = evento;
                break;
            }
        }

        if (eventoEncontrado == null) {
            throw new IllegalArgumentException(
                "Evento não localizado: " + eventoId
            );
        }

        int ingressosVendidos = 0;

        for (Venda venda : this.vendas) {
            if (venda.getEvento().getID().equals(eventoId)) {
                ingressosVendidos += venda.getIngressos().size();
            }
        }

        return (eventoEncontrado.getCapacidade() - ingressosVendidos);
    }

    public List<Evento> listarEventosFuturos() {

        List<Evento> eventosFuturos= new ArrayList<>();

        for(Evento evento : this.eventos){
            if(!evento.isPassado()){
                eventosFuturos.add(evento);
            }
        }
        return eventosFuturos;

     }

   public BigDecimal calcularArrecadacaoTotal(String eventoId) {
        Evento eventoEncontrado = null;
        ModalidadeEvento modalidadeEncontrada = null;

        for (Evento evento : this.eventos) {
            if (evento.getID().equals(eventoId)) {
                eventoEncontrado = evento;
                break;
            }
        }

        if (eventoEncontrado == null) {
            throw new IllegalArgumentException(
                "Evento não localizado: " + eventoId
            );
        }

        for (ModalidadeEvento modalidade : this.modalidades) {
            if (modalidade.getEventoId().equals(eventoId)) {
                modalidadeEncontrada = modalidade;
                break;
            }
        }

        if (modalidadeEncontrada == null) {
            throw new IllegalArgumentException(
                "Modalidade não localizada para o evento: " + eventoId
            );
        }

        BigDecimal arrecadacaoTotal = BigDecimal.ZERO;

        for (Venda venda : this.vendas) {
            if (venda.getEvento().getID().equals(eventoId)) {
                arrecadacaoTotal = arrecadacaoTotal.add(
                    venda.calcularValorTotal(modalidadeEncontrada)
                );
            }
        }
        return arrecadacaoTotal;
    }
}
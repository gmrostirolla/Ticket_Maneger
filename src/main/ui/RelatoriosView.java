package main.ui;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import main.Evento;
import main.GerenciadorEventos;
import main.Sistema;

/**
 * Funcionalidades 7 e 8: arrecadação, ocupação e consultas gerenciais.
 * Os cálculos são feitos com streams no GerenciadorEventos;
 * a tela só escolhe o que mostrar.
 *
 * Consultas exibidas aqui: eventos futuros ordenados por data, quantidade
 * vendida por evento, arrecadação por evento, arrecadação por modalidade,
 * ranking por ingressos vendidos, percentual de ocupação, modalidade mais
 * vendida e participantes com entrada antecipada por evento.
 * (A consulta por período/local está na tela Eventos.)
 */
@Route(value = "relatorios", layout = LayoutPrincipal.class)
@PageTitle("Relatórios")
public class RelatoriosView extends VerticalLayout {
    private final GerenciadorEventos gerenciador = Sistema.gerenciador();

    // Resultados das consultas, recalculados ao abrir a tela
    private Map<String, Integer> vendidosPorEvento;
    private Map<String, Double> ocupacaoPorEvento;
    private Map<String, BigDecimal> arrecadacaoPorEvento;
    private Map<String, Long> antecipadosPorEvento;
    private List<Evento> ranking;

    private final Grid<Evento> resumo = new Grid<>();
    private final Grid<Evento> gridRanking = new Grid<>();
    private final Grid<Evento> futuros = new Grid<>();

    private final ComboBox<Evento> eventoEscolhido = new ComboBox<>("Evento");
    private final Grid<Map.Entry<String, BigDecimal>> porModalidade = new Grid<>();
    private final Span maisVendida = new Span();

    public RelatoriosView() {
        setSizeFull();
        calcularConsultas();
        configurarGrids();
        configurarPorEvento();

        HorizontalLayout linha2 = new HorizontalLayout(
                new VerticalLayout(new H3("Ranking por ingressos vendidos"), gridRanking),
                new VerticalLayout(new H3("Eventos futuros por data"), futuros));
        linha2.setWidthFull();

        VerticalLayout analiseEvento = new VerticalLayout(new H3("Análise de um evento"), eventoEscolhido,
                maisVendida, porModalidade);
        analiseEvento.setPadding(false);

        add(new H2("Relatórios"),
                new H3("Ocupação, arrecadação e entrada antecipada por evento"), resumo,
                linha2, analiseEvento);
    }

    private void calcularConsultas() {
        vendidosPorEvento = gerenciador.quantidadeIngressosPorEvento();
        ocupacaoPorEvento = gerenciador.percentualOcupacaoPorEvento();
        arrecadacaoPorEvento = gerenciador.arrecadacaoPorEvento();
        antecipadosPorEvento = gerenciador.entradaAntecipadaPorEvento();
        ranking = gerenciador.rankingEventosPorIngressosVendidos();
    }

    private void configurarGrids() {
        resumo.addColumn(Evento::getId).setHeader("Id").setAutoWidth(true);
        resumo.addColumn(Evento::getTitulo).setHeader("Evento").setAutoWidth(true);
        resumo.addColumn(e -> Formatos.data(e.getData())).setHeader("Data").setAutoWidth(true)
                .setComparator(Evento::getDataHoraInicio);
        resumo.addColumn(Evento::getCapacidade).setHeader("Capacidade").setAutoWidth(true);
        resumo.addColumn(e -> vendidosPorEvento.get(e.getId())).setHeader("Vendidos").setAutoWidth(true)
                .setComparator(e -> vendidosPorEvento.get(e.getId()));
        resumo.addColumn(e -> Formatos.percentual(ocupacaoPorEvento.get(e.getId()))).setHeader("Ocupação")
                .setAutoWidth(true).setComparator(e -> ocupacaoPorEvento.get(e.getId()));
        resumo.addColumn(e -> Formatos.dinheiro(arrecadacaoPorEvento.get(e.getId()))).setHeader("Arrecadação")
                .setAutoWidth(true).setComparator(e -> arrecadacaoPorEvento.get(e.getId()));
        resumo.addColumn(e -> antecipadosPorEvento.get(e.getId())).setHeader("Entrada antecipada (VIP)")
                .setAutoWidth(true);
        resumo.setItems(gerenciador.getEventos());
        resumo.setHeight("260px");

        gridRanking.addColumn(e -> ranking.indexOf(e) + 1 + "º").setHeader("Posição").setAutoWidth(true);
        gridRanking.addColumn(Evento::getTitulo).setHeader("Evento").setAutoWidth(true);
        gridRanking.addColumn(e -> vendidosPorEvento.get(e.getId())).setHeader("Ingressos vendidos")
                .setAutoWidth(true);
        gridRanking.setItems(ranking);
        gridRanking.setHeight("260px");

        futuros.addColumn(e -> Formatos.data(e.getData())).setHeader("Data").setAutoWidth(true);
        futuros.addColumn(e -> Formatos.hora(e.getHorarioInicio())).setHeader("Início").setAutoWidth(true);
        futuros.addColumn(Evento::getTitulo).setHeader("Evento").setAutoWidth(true);
        futuros.addColumn(Evento::getLocal).setHeader("Local").setAutoWidth(true);
        futuros.addColumn(e -> gerenciador.consultarDisponibilidade(e.getId())).setHeader("Disponíveis")
                .setAutoWidth(true);
        futuros.setItems(gerenciador.eventosFuturosOrdenadosPorData());
        futuros.setHeight("260px");
    }

    private void configurarPorEvento() {
        eventoEscolhido.setItems(gerenciador.getEventos());
        eventoEscolhido.setItemLabelGenerator(e -> e.getId() + " - " + e.getTitulo());
        eventoEscolhido.setWidth("360px");
        eventoEscolhido.addValueChangeListener(e -> mostrarEvento(e.getValue()));

        porModalidade.addColumn(entrada -> Formatos.modalidade(entrada.getKey())).setHeader("Modalidade");
        porModalidade.addColumn(entrada -> Formatos.dinheiro(entrada.getValue())).setHeader("Arrecadação");
        porModalidade.setHeight("230px");
        porModalidade.setWidth("420px");

        mostrarEvento(null);
    }

    private void mostrarEvento(Evento evento) {
        if (evento == null) {
            maisVendida.setText("Escolha um evento para ver a arrecadação por modalidade.");
            porModalidade.setItems(List.of());
            return;
        }
        String id = evento.getId();
        maisVendida.setText(gerenciador.modalidadeMaisVendida(id)
                .map(m -> "Modalidade mais vendida: " + Formatos.modalidade(m))
                .orElse("Ainda não há ingressos vendidos para este evento."));
        porModalidade.setItems(gerenciador.arrecadacaoPorModalidade(id).entrySet());
    }
}

package main.ui;

import java.math.BigDecimal;
import java.util.List;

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
import main.Ingresso;
import main.Sistema;
import main.Venda;

/**
 * Funcionalidade 5: consultar as vendas, seus ingressos individuais
 * e a disponibilidade de determinado evento.
 */
@Route(value = "vendas", layout = LayoutPrincipal.class)
@PageTitle("Vendas")
public class VendasView extends VerticalLayout {
    private final GerenciadorEventos gerenciador = Sistema.gerenciador();

    private final ComboBox<Evento> filtroEvento = new ComboBox<>("Evento");
    private final Span disponibilidade = new Span();
    private final Grid<Venda> gridVendas = new Grid<>();
    private final H3 tituloIngressos = new H3("Ingressos da venda");
    private final Grid<Ingresso> gridIngressos = new Grid<>();
    private Venda vendaSelecionada;

    public VendasView() {
        setSizeFull();
        configurarComponentes();
        montarTela();
        atualizarVendas();
    }

    private void configurarComponentes() {
        filtroEvento.setItems(gerenciador.getEventos());
        filtroEvento.setItemLabelGenerator(e -> e.getId() + " - " + e.getTitulo());
        filtroEvento.setPlaceholder("Todos");
        filtroEvento.setClearButtonVisible(true);
        filtroEvento.setWidth("360px");
        filtroEvento.addValueChangeListener(e -> atualizarVendas());

        gridVendas.addColumn(Venda::getId).setHeader("Venda").setAutoWidth(true);
        gridVendas.addColumn(v -> v.getEvento().getTitulo()).setHeader("Evento").setAutoWidth(true);
        gridVendas.addColumn(Venda::getComprador).setHeader("Comprador").setAutoWidth(true);
        gridVendas.addColumn(v -> Formatos.dataHora(v.getDataHora())).setHeader("Data/hora").setAutoWidth(true)
                .setComparator(Venda::getDataHora);
        gridVendas.addColumn(v -> v.getIngressos().size()).setHeader("Ingressos").setAutoWidth(true);
        gridVendas.addColumn(v -> Formatos.dinheiro(totalDa(v))).setHeader("Valor total").setAutoWidth(true);
        gridVendas.setHeight("320px");
        gridVendas.asSingleSelect().addValueChangeListener(e -> mostrarIngressos(e.getValue()));

        gridIngressos.addColumn(Ingresso::getId).setHeader("Id").setAutoWidth(true);
        gridIngressos.addColumn(i -> Formatos.modalidade(i)).setHeader("Modalidade").setAutoWidth(true);
        gridIngressos.addColumn(Ingresso::getParticipanteNome).setHeader("Participante").setAutoWidth(true);
        gridIngressos.addColumn(Ingresso::getParticipanteCpf).setHeader("CPF").setAutoWidth(true);
        gridIngressos.addColumn(Ingresso::getJustificativa).setHeader("Justificativa").setAutoWidth(true);
        // Polimorfismo: o preço de cada ingresso vem da sua própria classe
        gridIngressos.addColumn(i -> Formatos.dinheiro(precoDe(i))).setHeader("Preço").setAutoWidth(true);
        gridIngressos.addColumn(i -> i.permiteEntradaAntecipada() ? "Sim" : "Não")
                .setHeader("Entrada antecipada").setAutoWidth(true);
    }

    private void montarTela() {
        HorizontalLayout filtros = new HorizontalLayout(filtroEvento, disponibilidade);
        filtros.setAlignItems(Alignment.BASELINE);
        add(new H2("Vendas registradas"), filtros, gridVendas, tituloIngressos, gridIngressos);
    }

    private void atualizarVendas() {
        Evento evento = filtroEvento.getValue();
        List<Venda> vendas;
        if (evento == null) {
            vendas = gerenciador.getVendas();
            disponibilidade.setText(vendas.size() + " venda(s)");
        } else {
            String id = evento.getId();
            vendas = gerenciador.listarVendasDoEvento(id);
            disponibilidade.setText(vendas.size() + " venda(s) - Disponíveis: "
                    + gerenciador.consultarDisponibilidade(id) + " de " + evento.getCapacidade()
                    + " (promocionais: " + gerenciador.consultarDisponibilidadePromocional(id) + ")");
        }
        gridVendas.setItems(vendas);
        mostrarIngressos(null);
    }

    private void mostrarIngressos(Venda venda) {
        vendaSelecionada = venda;
        if (venda == null) {
            tituloIngressos.setText("Selecione uma venda para ver os ingressos");
            gridIngressos.setItems(List.of());
            return;
        }
        tituloIngressos.setText("Ingressos da venda " + venda.getId() + " - comprador: " + venda.getComprador());
        gridIngressos.setItems(venda.getIngressos());
    }

    private BigDecimal precoDe(Ingresso ingresso) {
        Evento evento = vendaSelecionada.getEvento();
        return ingresso.calcularPreco(evento, gerenciador.buscarModalidade(evento.getId()));
    }

    private BigDecimal totalDa(Venda venda) {
        return venda.calcularValorTotal(gerenciador.buscarModalidade(venda.getEvento().getId()));
    }
}

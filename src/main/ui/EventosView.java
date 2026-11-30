package main.ui;

import java.time.LocalDate;
import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import main.Evento;
import main.GerenciadorEventos;
import main.ModalidadeEvento;
import main.Sistema;

/**
 * Funcionalidades 1 e 6: listar eventos (todos, futuros ou já realizados)
 * e consultar os detalhes, incluindo disponibilidade, ocupação e arrecadação.
 * Também atende à consulta gerencial "eventos filtrados por período ou local".
 */
@Route(value = "", layout = LayoutPrincipal.class)
@PageTitle("Eventos")
public class EventosView extends VerticalLayout {
    private static final String TODOS = "Todos";
    private static final String FUTUROS = "Futuros";
    private static final String REALIZADOS = "Já realizados";

    private final GerenciadorEventos gerenciador = Sistema.gerenciador();

    private final ComboBox<String> filtroSituacao = new ComboBox<>("Situação");
    private final ComboBox<String> filtroLocal = new ComboBox<>("Local");
    private final DatePicker filtroInicio = new DatePicker("De");
    private final DatePicker filtroFim = new DatePicker("Até");
    private final Span totalEncontrado = new Span();
    private final Grid<Evento> grid = new Grid<>();

    private final H3 detalheTitulo = new H3("Selecione um evento");
    private final VerticalLayout detalheTexto = new VerticalLayout();
    private final Button vender = new Button("Vender ingressos", VaadinIcon.CART.create());

    public EventosView() {
        setSizeFull();
        configurarFiltros();
        configurarGrid();
        montarTela();
        atualizarGrid();
        mostrarDetalhes(null);
    }

    private void configurarFiltros() {
        filtroSituacao.setItems(TODOS, FUTUROS, REALIZADOS);
        filtroSituacao.setValue(TODOS);
        filtroSituacao.addValueChangeListener(evento -> atualizarGrid());

        filtroLocal.setItems(gerenciador.listarLocais());
        filtroLocal.setPlaceholder("Todos");
        filtroLocal.setClearButtonVisible(true);
        filtroLocal.addValueChangeListener(evento -> atualizarGrid());

        filtroInicio.setLocale(Formatos.BRASIL);
        filtroFim.setLocale(Formatos.BRASIL);
        filtroInicio.setClearButtonVisible(true);
        filtroFim.setClearButtonVisible(true);
        // Um campo restringe o outro: o fim nunca pode ser antes do início
        filtroInicio.addValueChangeListener(evento -> {
            filtroFim.setMin(evento.getValue());
            atualizarGrid();
        });
        filtroFim.addValueChangeListener(evento -> atualizarGrid());
    }

    private void configurarGrid() {
        grid.addColumn(Evento::getId).setHeader("Id").setAutoWidth(true);
        grid.addColumn(Evento::getTitulo).setHeader("Título").setAutoWidth(true).setSortable(true);
        grid.addColumn(e -> Formatos.data(e.getData())).setHeader("Data").setAutoWidth(true)
                .setComparator(Evento::getDataHoraInicio);
        grid.addColumn(e -> Formatos.hora(e.getHorarioInicio())).setHeader("Início").setAutoWidth(true);
        grid.addColumn(Evento::getLocal).setHeader("Local").setAutoWidth(true).setSortable(true);
        grid.addColumn(Evento::getCapacidade).setHeader("Capacidade").setAutoWidth(true);
        grid.addColumn(e -> Formatos.dinheiro(e.getPrecoBase())).setHeader("Preço-base").setAutoWidth(true);
        grid.addColumn(e -> gerenciador.consultarDisponibilidade(e.getId())).setHeader("Disponíveis")
                .setAutoWidth(true);
        grid.addColumn(e -> e.isPassado() ? "Realizado" : "Futuro").setHeader("Situação").setAutoWidth(true);
        grid.asSingleSelect().addValueChangeListener(evento -> mostrarDetalhes(evento.getValue()));
    }

    private void montarTela() {
        Button novo = new Button("Novo evento", VaadinIcon.PLUS.create(),
                evento -> getUI().ifPresent(ui -> ui.navigate(CadastroEventoView.class)));

        HorizontalLayout filtros = new HorizontalLayout(filtroSituacao, filtroLocal, filtroInicio, filtroFim,
                totalEncontrado, novo);
        filtros.setAlignItems(Alignment.BASELINE);

        vender.addThemeVariants(ButtonVariant.PRIMARY);
        vender.addClickListener(evento -> {
            Evento selecionado = grid.asSingleSelect().getValue();
            // Leva o id do evento na URL: /venda/E003
            getUI().ifPresent(ui -> ui.navigate(VendaView.class, selecionado.getId()));
        });

        VerticalLayout detalhes = new VerticalLayout(detalheTitulo, detalheTexto, vender);
        detalhes.setWidth("380px");
        detalheTexto.setPadding(false);
        detalheTexto.setSpacing(false);

        HorizontalLayout centro = new HorizontalLayout(grid, detalhes);
        centro.setSizeFull();
        centro.setFlexGrow(1, grid);

        add(filtros, centro);
    }

    /**
     * A situação usa listarEventosFuturos()/listarEventosRealizados();
     * período e local usam a consulta filtrarEventos() (Stream API).
     */
    private void atualizarGrid() {
        String situacao = filtroSituacao.getValue();
        List<Evento> porSituacao;
        if (FUTUROS.equals(situacao)) {
            porSituacao = gerenciador.listarEventosFuturos();
        } else if (REALIZADOS.equals(situacao)) {
            porSituacao = gerenciador.listarEventosRealizados();
        } else {
            porSituacao = gerenciador.getEventos();
        }

        LocalDate de = filtroInicio.getValue();
        LocalDate ate = filtroFim.getValue();
        List<Evento> encontrados = gerenciador.filtrarEventos(de, ate, filtroLocal.getValue()).stream()
                .filter(porSituacao::contains)
                .toList();

        grid.setItems(encontrados);
        totalEncontrado.setText(encontrados.size() + " evento(s)");
    }

    private void mostrarDetalhes(Evento evento) {
        detalheTexto.removeAll();
        if (evento == null) {
            detalheTitulo.setText("Selecione um evento");
            vender.setEnabled(false);
            return;
        }
        String id = evento.getId();
        ModalidadeEvento promo = gerenciador.buscarModalidade(id);

        detalheTitulo.setText(evento.getTitulo());
        detalheTexto.add(
                new Span(evento.getDescricao()),
                new Span("Data: " + Formatos.data(evento.getData()) + " às " + Formatos.hora(evento.getHorarioInicio())
                        + (evento.isPassado() ? " (já realizado)" : "")),
                new Span("Local: " + evento.getLocal()),
                new Span("Preço-base: " + Formatos.dinheiro(evento.getPrecoBase())),
                new Span("Promocional: " + promo.getDescontoPromocionalPercentual() + "% de desconto, limite de "
                        + promo.getLimitePromocional() + " ingresso(s)"),
                new Span("Capacidade: " + evento.getCapacidade()
                        + " | Vendidos: " + gerenciador.quantidadeIngressosVendidos(id)),
                new Span("Disponíveis: " + gerenciador.consultarDisponibilidade(id)
                        + " | Promocionais disponíveis: " + gerenciador.consultarDisponibilidadePromocional(id)),
                new Span("Ocupação: " + Formatos.percentual(gerenciador.calcularOcupacao(id))),
                new Span("Arrecadação: " + Formatos.dinheiro(gerenciador.calcularArrecadacaoTotal(id))),
                new Span("Entrada antecipada (VIP): " + gerenciador.quantidadeEntradaAntecipada(id)
                        + " participante(s)"));
        // Eventos passados podem ser consultados, mas não aceitam novas vendas
        vender.setEnabled(!evento.isPassado());
    }
}

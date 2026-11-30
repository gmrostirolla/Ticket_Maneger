package main.ui;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.BeforeEvent;
import com.vaadin.flow.router.HasUrlParameter;
import com.vaadin.flow.router.OptionalParameter;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import main.Evento;
import main.GerenciadorEventos;
import main.Ingresso;
import main.Inteira;
import main.MeiaEntrada;
import main.ModalidadeEvento;
import main.Promocional;
import main.Sistema;
import main.VIP;
import main.Venda;

/**
 * Funcionalidades 3 e 4: registrar uma venda com vários ingressos,
 * de modalidades possivelmente diferentes.
 *
 * A lista "ingressos" é estado da TELA: enquanto o usuário monta a venda,
 * nada é registrado. Ao confirmar, a tela entrega a venda inteira ao
 * GerenciadorEventos, que valida o conjunto e registra tudo ou nada.
 * Se uma regra falhar, a lista continua como estava, para o usuário corrigir.
 *
 * Rotas: /venda e /venda/E003 (já abre com o evento escolhido).
 */
@Route(value = "venda", layout = LayoutPrincipal.class)
@PageTitle("Nova venda")
public class VendaView extends VerticalLayout implements HasUrlParameter<String> {
    private static final String INTEIRA = "Inteira";
    private static final String MEIA = "Meia-entrada";
    private static final String VIP_ = "VIP";
    private static final String PROMOCIONAL = "Promocional";

    private final GerenciadorEventos gerenciador = Sistema.gerenciador();

    // Estado da tela: os ingressos escolhidos, ainda não vendidos
    private final List<Ingresso> ingressos = new ArrayList<>();
    private int proximoNumeroIngresso;

    private final ComboBox<Evento> evento = new ComboBox<>("Evento");
    private final TextField comprador = new TextField("Comprador");

    private final ComboBox<String> modalidade = new ComboBox<>("Modalidade");
    private final TextField participanteNome = new TextField("Nome do participante");
    private final TextField participanteCpf = new TextField("CPF do participante");
    private final TextField justificativa = new TextField("Justificativa da meia-entrada");
    private final Button adicionar = new Button("Adicionar ingresso", VaadinIcon.PLUS.create());

    private final Grid<Ingresso> gridIngressos = new Grid<>();
    private final Span resumo = new Span();
    private final Span disponibilidade = new Span();
    private final Button confirmar = new Button("Confirmar venda", VaadinIcon.CHECK.create());
    private final Button descartar = new Button("Descartar ingressos");

    public VendaView() {
        setSizeFull();
        proximoNumeroIngresso = gerenciador.proximoNumeroIngresso();
        configurarComponentes();
        registrarOuvintes();
        montarTela();
        atualizarTela();
    }

    /** Chamado pelo roteador quando a URL traz o id do evento (/venda/E003). */
    @Override
    public void setParameter(BeforeEvent beforeEvent, @OptionalParameter String eventoId) {
        if (eventoId == null || !gerenciador.existeEvento(eventoId)) {
            return;
        }
        Evento escolhido = gerenciador.buscarEvento(eventoId);
        if (escolhido.isPassado()) {
            Notification.show("O evento " + eventoId + " já foi realizado e não aceita novas vendas.",
                    5000, Notification.Position.MIDDLE).addThemeVariants(NotificationVariant.WARNING);
            return;
        }
        evento.setValue(escolhido);
    }

    private void configurarComponentes() {
        // Só eventos futuros aparecem: eventos passados não aceitam vendas
        evento.setItems(gerenciador.eventosFuturosOrdenadosPorData());
        evento.setItemLabelGenerator(e -> e.getId() + " - " + e.getTitulo() + " (" + Formatos.data(e.getData()) + ")");
        evento.setWidth("420px");
        evento.setRequiredIndicatorVisible(true);
        comprador.setRequiredIndicatorVisible(true);
        comprador.setValueChangeMode(ValueChangeMode.LAZY);
        comprador.setWidth("320px");

        modalidade.setItems(INTEIRA, MEIA, VIP_, PROMOCIONAL);
        modalidade.setValue(INTEIRA);
        participanteCpf.setMaxLength(11);
        participanteCpf.setAllowedCharPattern("[0-9]");
        participanteCpf.setHelperText("11 dígitos, sem pontos ou traço");
        justificativa.setPlaceholder("Ex.: estudante, idoso");
        justificativa.setVisible(false);

        gridIngressos.addColumn(Ingresso::getId).setHeader("Id").setAutoWidth(true);
        gridIngressos.addColumn(i -> Formatos.modalidade(i)).setHeader("Modalidade").setAutoWidth(true);
        gridIngressos.addColumn(Ingresso::getParticipanteNome).setHeader("Participante").setAutoWidth(true);
        gridIngressos.addColumn(Ingresso::getParticipanteCpf).setHeader("CPF").setAutoWidth(true);
        gridIngressos.addColumn(Ingresso::getJustificativa).setHeader("Justificativa").setAutoWidth(true);
        // Polimorfismo: cada ingresso calcula o próprio preço
        gridIngressos.addColumn(i -> evento.isEmpty() ? "-" : Formatos.dinheiro(precoDe(i)))
                .setHeader("Preço").setAutoWidth(true);
        gridIngressos.addColumn(i -> i.permiteEntradaAntecipada() ? "Sim (60 min antes)" : "Não")
                .setHeader("Entrada antecipada").setAutoWidth(true);
        // Um botão por linha: a lambda "lembra" qual ingresso é aquela linha
        gridIngressos.addComponentColumn(ingresso -> {
            Button remover = new Button(VaadinIcon.TRASH.create(), e -> remover(ingresso));
            remover.addThemeVariants(ButtonVariant.SMALL, ButtonVariant.ERROR, ButtonVariant.TERTIARY);
            return remover;
        }).setHeader("Remover");

        adicionar.addThemeVariants(ButtonVariant.PRIMARY);
        confirmar.addThemeVariants(ButtonVariant.PRIMARY);
    }

    private void registrarOuvintes() {
        evento.addValueChangeListener(e -> atualizarTela());
        comprador.addValueChangeListener(e -> atualizarTela());
        // Justificativa só existe para meia-entrada
        modalidade.addValueChangeListener(e -> justificativa.setVisible(MEIA.equals(e.getValue())));
        adicionar.addClickListener(e -> adicionar());
        confirmar.addClickListener(e -> pedirConfirmacao());
        descartar.addClickListener(e -> {
            ingressos.clear();
            atualizarTela();
        });
    }

    private void montarTela() {
        HorizontalLayout cabecalho = new HorizontalLayout(evento, comprador);
        HorizontalLayout formIngresso = new HorizontalLayout(modalidade, participanteNome, participanteCpf,
                justificativa, adicionar);
        formIngresso.setAlignItems(Alignment.BASELINE);

        add(new H2("Nova venda"), cabecalho,
                new H3("Ingressos"), formIngresso,
                gridIngressos, resumo, disponibilidade,
                new HorizontalLayout(confirmar, descartar));
    }

    // ---------- Alterações da lista de ingressos (só a tela muda) ----------

    private void adicionar() {
        try {
            String cpf = participanteCpf.getValue();
            // Retorno imediato ao usuário; a regra também é verificada no registrarVenda
            boolean cpfRepetido = ingressos.stream().anyMatch(i -> i.getParticipanteCpf().equals(cpf));
            if (cpfRepetido) {
                throw new IllegalArgumentException("O CPF " + cpf + " já está nesta venda.");
            }
            Ingresso novo = criarIngresso();   // o construtor valida nome, CPF e justificativa
            ingressos.add(novo);
            proximoNumeroIngresso++;
            participanteNome.clear();
            participanteCpf.clear();
            justificativa.clear();
            participanteNome.focus();
            atualizarTela();
        } catch (IllegalArgumentException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.ERROR);
        }
    }

    /** A tela escolhe QUAL subclasse instanciar; o preço é calculado por ela mesma. */
    private Ingresso criarIngresso() {
        if (modalidade.isEmpty()) {
            throw new IllegalArgumentException("Escolha a modalidade do ingresso.");
        }
        String id = String.format("I%04d", proximoNumeroIngresso);
        String nome = participanteNome.getValue().trim();
        String cpf = participanteCpf.getValue();
        return switch (modalidade.getValue()) {
            case MEIA -> new MeiaEntrada(id, nome, cpf, justificativa.getValue().trim());
            case VIP_ -> new VIP(id, nome, cpf, "");
            case PROMOCIONAL -> new Promocional(id, nome, cpf, "");
            default -> new Inteira(id, nome, cpf, "");
        };
    }

    private void remover(Ingresso ingresso) {
        ingressos.remove(ingresso);
        atualizarTela();
    }

    private BigDecimal precoDe(Ingresso ingresso) {
        Evento e = evento.getValue();
        return ingresso.calcularPreco(e, gerenciador.buscarModalidade(e.getId()));
    }

    /** Toda mudança de estado termina aqui: a tela inteira é recalculada. */
    private void atualizarTela() {
        gridIngressos.setItems(ingressos);
        resumo.setText(textoDoResumo());

        Evento e = evento.getValue();
        if (e == null) {
            disponibilidade.setText("Escolha o evento para ver preços e disponibilidade.");
        } else {
            disponibilidade.setText("Disponíveis neste evento: " + gerenciador.consultarDisponibilidade(e.getId())
                    + " ingresso(s), dos quais " + gerenciador.consultarDisponibilidadePromocional(e.getId())
                    + " promocional(is).");
        }

        confirmar.setEnabled(e != null && !comprador.getValue().isBlank() && !ingressos.isEmpty());
        descartar.setEnabled(!ingressos.isEmpty());
    }

    private String textoDoResumo() {
        String texto = ingressos.size() + " ingresso(s)";
        if (!evento.isEmpty() && !ingressos.isEmpty()) {
            BigDecimal total = ingressos.stream()
                    .map(this::precoDe)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            texto += " - Total: " + Formatos.dinheiro(total);
        }
        return texto;
    }

    // ---------- Confirmação e registro ----------

    private void pedirConfirmacao() {
        Dialog dialogo = new Dialog();
        dialogo.setHeaderTitle("Confirmar venda");
        dialogo.add(new Paragraph("Comprador: " + comprador.getValue().trim()));
        dialogo.add(new Paragraph("Evento: " + evento.getValue().getTitulo()));
        dialogo.add(new Paragraph(textoDoResumo()));

        Button sim = new Button("Confirmar", e -> {
            dialogo.close();
            registrar();
        });
        sim.addThemeVariants(ButtonVariant.PRIMARY);
        Button nao = new Button("Voltar", e -> dialogo.close());

        dialogo.getFooter().add(nao, sim);
        dialogo.open();
    }

    private void registrar() {
        try {
            Evento e = evento.getValue();
            Venda venda = new Venda(gerenciador.proximoIdVenda(), comprador.getValue().trim(),
                    LocalDateTime.now(), ingressos, e);
            gerenciador.registrarVenda(venda);   // valida tudo; registra tudo ou nada

            ModalidadeEvento promo = gerenciador.buscarModalidade(e.getId());
            Notification.show("Venda " + venda.getId() + " registrada: " + venda.getIngressos().size()
                    + " ingresso(s), total " + Formatos.dinheiro(venda.calcularValorTotal(promo)),
                    5000, Notification.Position.BOTTOM_START)
                    .addThemeVariants(NotificationVariant.SUCCESS);
            ingressos.clear();
            comprador.clear();
            proximoNumeroIngresso = gerenciador.proximoNumeroIngresso();
        } catch (IllegalArgumentException ex) {
            // Nada foi registrado: os ingressos continuam como estavam, para o usuário corrigir
            Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.ERROR);
        }
        atualizarTela();
    }
}

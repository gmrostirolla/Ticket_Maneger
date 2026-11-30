package main.ui;

import java.time.Duration;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.timepicker.TimePicker;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import main.Evento;
import main.GerenciadorEventos;
import main.ModalidadeEvento;
import main.Sistema;

/**
 * Funcionalidade 2: cadastrar um novo evento, incluindo os parâmetros da
 * modalidade promocional. Dois níveis de validação:
 *  - durante o preenchimento: o id é conferido assim que é digitado;
 *  - ao salvar: os construtores e o GerenciadorEventos validam de verdade
 *    e a tela mostra a mensagem da exceção.
 * Não há edição nem exclusão de eventos (item 3.1).
 */
@Route(value = "novo-evento", layout = LayoutPrincipal.class)
@PageTitle("Novo evento")
public class CadastroEventoView extends VerticalLayout {
    private final GerenciadorEventos gerenciador = Sistema.gerenciador();

    private final TextField id = new TextField("Identificador");
    private final TextField titulo = new TextField("Título");
    private final TextArea descricao = new TextArea("Descrição");
    private final DatePicker data = new DatePicker("Data");
    private final TimePicker horario = new TimePicker("Horário de início");
    private final TextField local = new TextField("Local");
    private final IntegerField capacidade = new IntegerField("Capacidade máxima");
    private final BigDecimalField precoBase = new BigDecimalField("Preço-base (R$)");

    private final IntegerField desconto = new IntegerField("Desconto promocional (%)");
    private final IntegerField limitePromocional = new IntegerField("Limite de ingressos promocionais");

    private final Button salvar = new Button("Salvar");
    private final Button limpar = new Button("Limpar");

    public CadastroEventoView() {
        configurarCampos();
        registrarOuvintes();
        montarTela();
    }

    private void configurarCampos() {
        id.setRequiredIndicatorVisible(true);
        id.setPlaceholder("Ex.: E006");
        titulo.setRequiredIndicatorVisible(true);
        data.setRequiredIndicatorVisible(true);
        data.setLocale(Formatos.BRASIL);
        horario.setRequiredIndicatorVisible(true);
        horario.setLocale(Formatos.BRASIL);
        horario.setStep(Duration.ofMinutes(15));
        local.setRequiredIndicatorVisible(true);
        capacidade.setRequiredIndicatorVisible(true);
        capacidade.setMin(1);
        capacidade.setStepButtonsVisible(true);
        precoBase.setRequiredIndicatorVisible(true);

        desconto.setRequiredIndicatorVisible(true);
        desconto.setMin(0);
        desconto.setMax(100);
        desconto.setStepButtonsVisible(true);
        limitePromocional.setRequiredIndicatorVisible(true);
        limitePromocional.setMin(0);
        limitePromocional.setStepButtonsVisible(true);

        salvar.addThemeVariants(ButtonVariant.PRIMARY);
    }

    private void registrarOuvintes() {
        // Retorno imediato: assim que o id muda, a tela pergunta ao gerenciador
        id.addValueChangeListener(evento -> {
            boolean repetido = gerenciador.existeEvento(evento.getValue().trim());
            id.setInvalid(repetido);
            id.setErrorMessage(repetido ? "Já existe um evento com este identificador" : null);
        });
        salvar.addClickListener(evento -> salvar());
        limpar.addClickListener(evento -> limpar());
    }

    private void montarTela() {
        FormLayout formEvento = new FormLayout(id, titulo, descricao, data, horario, local, capacidade, precoBase);
        formEvento.setMaxWidth("700px");
        FormLayout formPromo = new FormLayout(desconto, limitePromocional);
        formPromo.setMaxWidth("700px");

        add(new H2("Novo evento"), formEvento,
                new H3("Modalidade promocional"), formPromo,
                new HorizontalLayout(salvar, limpar));
    }

    private void salvar() {
        try {
            Evento novo = criarEvento();                                    // valida no construtor
            ModalidadeEvento promo = new ModalidadeEvento(novo.getId(),
                    obrigatorio(desconto, "o desconto promocional"),
                    obrigatorio(limitePromocional, "o limite promocional"));  // valida no construtor
            gerenciador.cadastrarEvento(novo, promo);                       // id único
            Notification.show("Evento '" + novo.getTitulo() + "' cadastrado com o id " + novo.getId())
                    .addThemeVariants(NotificationVariant.SUCCESS);
            limpar();
        } catch (IllegalArgumentException ex) {
            Notification.show(ex.getMessage(), 5000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.ERROR);
        }
    }

    /** Traduz o formulário num objeto do domínio; quem valida os dados é o construtor. */
    private Evento criarEvento() {
        return new Evento(
                id.getValue().trim(),
                titulo.getValue().trim(),
                descricao.getValue().trim(),
                data.getValue(),
                local.getValue().trim(),
                obrigatorio(capacidade, "a capacidade"),
                precoBase.getValue(),
                horario.getValue());
    }

    /** IntegerField vazio devolve null; o construtor espera int. */
    private int obrigatorio(IntegerField campo, String nome) {
        if (campo.getValue() == null) {
            throw new IllegalArgumentException("Informe " + nome + ".");
        }
        return campo.getValue();
    }

    private void limpar() {
        id.clear();
        titulo.clear();
        descricao.clear();
        data.clear();
        horario.clear();
        local.clear();
        capacidade.clear();
        precoBase.clear();
        desconto.clear();
        limitePromocional.clear();
        id.focus();
    }
}

package main;

public final class Sistema {
    private static final GerenciadorEventos GERENCIADOR = criarGerenciador();

    private Sistema() {
    }

    private static GerenciadorEventos criarGerenciador() {
        GerenciadorEventos gerenciador = new GerenciadorEventos();
        gerenciador.carregarDadosIniciais();
        return gerenciador;
    }

    public static GerenciadorEventos gerenciador() {
        return GERENCIADOR;
    }
}

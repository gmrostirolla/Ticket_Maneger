package main;

public class Main {

    public static void main(String[] args) {

        GerenciadorEventos gerenciador = new GerenciadorEventos();

        System.out.println("Iniciando carregamento dos dados...");

        gerenciador.carregarDadosIniciais();

        System.out.println("Dados carregados com sucesso!");
    }
}
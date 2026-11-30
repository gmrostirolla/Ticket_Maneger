package main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class App {

    public static void main(String[] args) {
        // Fail Fast: carrega e valida os CSV antes de subir o servidor.
        // Se algum arquivo estiver inconsistente, a aplicação nem inicia.
        Sistema.gerenciador();
        SpringApplication.run(App.class, args);
    }
}

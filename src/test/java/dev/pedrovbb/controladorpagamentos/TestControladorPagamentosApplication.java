package dev.pedrovbb.controladorpagamentos;

import org.springframework.boot.SpringApplication;

public class TestControladorPagamentosApplication {

    public static void main(String[] args) {
        SpringApplication.from(ControladorPagamentosApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}

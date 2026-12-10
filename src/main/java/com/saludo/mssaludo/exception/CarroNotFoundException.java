package com.saludo.mssaludo.exception;

public class CarroNotFoundException extends RuntimeException {

    public CarroNotFoundException(Integer id) {
        super("No existe el carro con id " + id);
    }
}

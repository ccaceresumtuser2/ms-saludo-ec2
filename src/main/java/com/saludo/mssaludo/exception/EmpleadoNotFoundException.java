package com.saludo.mssaludo.exception;

public class EmpleadoNotFoundException extends RuntimeException {

    public EmpleadoNotFoundException(Integer id) {
        super("No existe el empleado con id " + id);
    }
}

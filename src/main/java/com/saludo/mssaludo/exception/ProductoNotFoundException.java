package com.saludo.mssaludo.exception;

public class ProductoNotFoundException extends RuntimeException {

    public ProductoNotFoundException(Integer id) {
        super("No existe el producto con id " + id);
    }
}

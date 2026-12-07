package com.saludo.mssaludo.service;

import com.saludo.mssaludo.dto.ProductoRequest;
import com.saludo.mssaludo.exception.ProductoNotFoundException;
import com.saludo.mssaludo.model.Producto;
import com.saludo.mssaludo.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository repository;

    public ProductoService(ProductoRepository repository) {
        this.repository = repository;
    }

    public List<Producto> listar() {
        return repository.findAll();
    }

    public Producto buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new ProductoNotFoundException(id));
    }

    @Transactional
    public Producto crear(ProductoRequest datos) {
        Producto producto = new Producto();
        copiar(datos, producto);
        return repository.saveAndFlush(producto);
    }

    @Transactional
    public Producto actualizar(Integer id, ProductoRequest datos) {
        Producto producto = buscar(id);
        copiar(datos, producto);
        return repository.saveAndFlush(producto);
    }

    @Transactional
    public void eliminar(Integer id) {
        repository.delete(buscar(id));
    }

    private void copiar(ProductoRequest datos, Producto producto) {
        producto.setNombre(datos.nombre());
        producto.setCategoria(datos.categoria());
        producto.setPrecio(datos.precio());
        producto.setStock(datos.stock());
    }
}

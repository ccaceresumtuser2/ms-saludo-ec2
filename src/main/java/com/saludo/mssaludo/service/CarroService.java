package com.saludo.mssaludo.service;

import com.saludo.mssaludo.dto.CarroRequest;
import com.saludo.mssaludo.exception.CarroNotFoundException;
import com.saludo.mssaludo.model.Carro;
import com.saludo.mssaludo.repository.CarroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CarroService {

    private final CarroRepository repository;

    public CarroService(CarroRepository repository) {
        this.repository = repository;
    }

    public List<Carro> listar() {
        return repository.findAll();
    }

    public Carro buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new CarroNotFoundException(id));
    }

    @Transactional
    public Carro crear(CarroRequest datos) {
        Carro carro = new Carro();
        copiar(datos, carro);
        return repository.saveAndFlush(carro);
    }

    @Transactional
    public Carro actualizar(Integer id, CarroRequest datos) {
        Carro carro = buscar(id);
        copiar(datos, carro);
        return repository.saveAndFlush(carro);
    }

    @Transactional
    public void eliminar(Integer id) {
        repository.delete(buscar(id));
    }

    private void copiar(CarroRequest datos, Carro carro) {
        carro.setMarca(datos.marca());
        carro.setModelo(datos.modelo());
        carro.setAnio(datos.anio());
        carro.setColor(datos.color());
        carro.setPlaca(datos.placa());
        carro.setPrecio(datos.precio());
        carro.setKilometraje(datos.kilometraje());
    }
}

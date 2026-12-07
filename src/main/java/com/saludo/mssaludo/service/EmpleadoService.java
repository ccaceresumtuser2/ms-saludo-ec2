package com.saludo.mssaludo.service;

import com.saludo.mssaludo.dto.EmpleadoRequest;
import com.saludo.mssaludo.exception.EmpleadoNotFoundException;
import com.saludo.mssaludo.model.Empleado;
import com.saludo.mssaludo.repository.EmpleadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EmpleadoService {

    private final EmpleadoRepository repository;

    public EmpleadoService(EmpleadoRepository repository) {
        this.repository = repository;
    }

    public List<Empleado> listar() {
        return repository.findAll();
    }

    public Empleado buscar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new EmpleadoNotFoundException(id));
    }

    @Transactional
    public Empleado crear(EmpleadoRequest datos) {
        Empleado empleado = new Empleado();
        copiar(datos, empleado);
        return repository.saveAndFlush(empleado);
    }

    @Transactional
    public Empleado actualizar(Integer id, EmpleadoRequest datos) {
        Empleado empleado = buscar(id);
        copiar(datos, empleado);
        return repository.saveAndFlush(empleado);
    }

    @Transactional
    public void eliminar(Integer id) {
        repository.delete(buscar(id));
    }

    private void copiar(EmpleadoRequest datos, Empleado empleado) {
        empleado.setNombre(datos.nombre());
        empleado.setApellido(datos.apellido());
        empleado.setCargo(datos.cargo());
        empleado.setSalario(datos.salario());
        empleado.setFechaIngreso(datos.fechaIngreso());
        empleado.setEmail(datos.email());
    }
}

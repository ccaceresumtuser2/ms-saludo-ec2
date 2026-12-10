package com.saludo.mssaludo.service;

import com.saludo.mssaludo.dto.EmpleadoRequest;
import com.saludo.mssaludo.exception.EmpleadoNotFoundException;
import com.saludo.mssaludo.model.Empleado;
import com.saludo.mssaludo.repository.EmpleadoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Pruebas unitarias del servicio: el repositorio es un mock, no hay base de datos. */
@ExtendWith(MockitoExtension.class)
class EmpleadoServiceTest {

    @Mock
    private EmpleadoRepository repository;

    @InjectMocks
    private EmpleadoService service;

    private final EmpleadoRequest datos = new EmpleadoRequest("Ana", "Gomez", "Desarrolladora",
            new BigDecimal("4500000.00"), LocalDate.of(2023, 2, 15), "ana@empresa.com");

    private Empleado empleado(Integer id) {
        Empleado e = new Empleado();
        e.setId(id);
        e.setNombre("Ana");
        e.setApellido("Gomez");
        e.setCargo("Desarrolladora");
        e.setSalario(new BigDecimal("4500000.00"));
        e.setFechaIngreso(LocalDate.of(2023, 2, 15));
        e.setEmail("ana@empresa.com");
        return e;
    }

    @Test
    void listarDevuelveTodosLosEmpleados() {
        when(repository.findAll()).thenReturn(List.of(empleado(1), empleado(2)));

        assertThat(service.listar()).hasSize(2);
    }

    @Test
    void buscarDevuelveElEmpleadoSiExiste() {
        when(repository.findById(1)).thenReturn(Optional.of(empleado(1)));

        assertThat(service.buscar(1).getNombre()).isEqualTo("Ana");
    }

    @Test
    void buscarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99))
                .isInstanceOf(EmpleadoNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crearCopiaLosDatosYGuarda() {
        when(repository.saveAndFlush(any(Empleado.class))).thenAnswer(inv -> inv.getArgument(0));

        Empleado creado = service.crear(datos);

        assertThat(creado.getNombre()).isEqualTo("Ana");
        assertThat(creado.getApellido()).isEqualTo("Gomez");
        assertThat(creado.getCargo()).isEqualTo("Desarrolladora");
        assertThat(creado.getSalario()).isEqualByComparingTo("4500000");
        assertThat(creado.getFechaIngreso()).isEqualTo(LocalDate.of(2023, 2, 15));
        assertThat(creado.getEmail()).isEqualTo("ana@empresa.com");
    }

    @Test
    void actualizarModificaElEmpleadoExistente() {
        Empleado existente = empleado(1);
        existente.setCargo("Practicante");
        when(repository.findById(1)).thenReturn(Optional.of(existente));
        when(repository.saveAndFlush(existente)).thenReturn(existente);

        Empleado actualizado = service.actualizar(1, datos);

        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getCargo()).isEqualTo("Desarrolladora");
    }

    @Test
    void actualizarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(99, datos)).isInstanceOf(EmpleadoNotFoundException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void eliminarBorraElEmpleadoExistente() {
        Empleado existente = empleado(1);
        when(repository.findById(1)).thenReturn(Optional.of(existente));

        service.eliminar(1);

        verify(repository).delete(existente);
    }

    @Test
    void eliminarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(99)).isInstanceOf(EmpleadoNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}

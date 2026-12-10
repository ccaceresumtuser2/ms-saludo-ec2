package com.saludo.mssaludo.service;

import com.saludo.mssaludo.dto.CarroRequest;
import com.saludo.mssaludo.exception.CarroNotFoundException;
import com.saludo.mssaludo.model.Carro;
import com.saludo.mssaludo.repository.CarroRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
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
class CarroServiceTest {

    @Mock
    private CarroRepository repository;

    @InjectMocks
    private CarroService service;

    private final CarroRequest datos = new CarroRequest("Toyota", "Corolla", 2022, "Blanco", "ABC123",
            new BigDecimal("95000000.00"), 25000);

    private Carro carro(Integer id) {
        Carro c = new Carro();
        c.setId(id);
        c.setMarca("Toyota");
        c.setModelo("Corolla");
        c.setAnio(2022);
        c.setColor("Blanco");
        c.setPlaca("ABC123");
        c.setPrecio(new BigDecimal("95000000.00"));
        c.setKilometraje(25000);
        return c;
    }

    @Test
    void listarDevuelveTodosLosCarros() {
        when(repository.findAll()).thenReturn(List.of(carro(1), carro(2)));

        assertThat(service.listar()).hasSize(2);
    }

    @Test
    void buscarDevuelveElCarroSiExiste() {
        when(repository.findById(1)).thenReturn(Optional.of(carro(1)));

        assertThat(service.buscar(1).getPlaca()).isEqualTo("ABC123");
    }

    @Test
    void buscarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99))
                .isInstanceOf(CarroNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crearCopiaLosDatosYGuarda() {
        when(repository.saveAndFlush(any(Carro.class))).thenAnswer(inv -> inv.getArgument(0));

        Carro creado = service.crear(datos);

        assertThat(creado.getMarca()).isEqualTo("Toyota");
        assertThat(creado.getModelo()).isEqualTo("Corolla");
        assertThat(creado.getAnio()).isEqualTo(2022);
        assertThat(creado.getColor()).isEqualTo("Blanco");
        assertThat(creado.getPlaca()).isEqualTo("ABC123");
        assertThat(creado.getPrecio()).isEqualByComparingTo("95000000");
        assertThat(creado.getKilometraje()).isEqualTo(25000);
    }

    @Test
    void actualizarModificaElCarroExistente() {
        Carro existente = carro(1);
        existente.setKilometraje(0);
        when(repository.findById(1)).thenReturn(Optional.of(existente));
        when(repository.saveAndFlush(existente)).thenReturn(existente);

        Carro actualizado = service.actualizar(1, datos);

        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getKilometraje()).isEqualTo(25000);
    }

    @Test
    void actualizarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(99, datos)).isInstanceOf(CarroNotFoundException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void eliminarBorraElCarroExistente() {
        Carro existente = carro(1);
        when(repository.findById(1)).thenReturn(Optional.of(existente));

        service.eliminar(1);

        verify(repository).delete(existente);
    }

    @Test
    void eliminarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(99)).isInstanceOf(CarroNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}

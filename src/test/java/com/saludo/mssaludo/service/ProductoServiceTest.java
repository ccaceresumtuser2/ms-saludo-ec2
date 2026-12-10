package com.saludo.mssaludo.service;

import com.saludo.mssaludo.dto.ProductoRequest;
import com.saludo.mssaludo.exception.ProductoNotFoundException;
import com.saludo.mssaludo.model.Producto;
import com.saludo.mssaludo.repository.ProductoRepository;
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
class ProductoServiceTest {

    @Mock
    private ProductoRepository repository;

    @InjectMocks
    private ProductoService service;

    private final ProductoRequest datos = new ProductoRequest("Mouse", "Accesorios", new BigDecimal("45000.00"), 50);

    private Producto producto(Integer id) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre("Mouse");
        p.setCategoria("Accesorios");
        p.setPrecio(new BigDecimal("45000.00"));
        p.setStock(50);
        return p;
    }

    @Test
    void listarDevuelveTodosLosProductos() {
        when(repository.findAll()).thenReturn(List.of(producto(1), producto(2)));

        assertThat(service.listar()).hasSize(2);
    }

    @Test
    void buscarDevuelveElProductoSiExiste() {
        when(repository.findById(1)).thenReturn(Optional.of(producto(1)));

        assertThat(service.buscar(1).getNombre()).isEqualTo("Mouse");
    }

    @Test
    void buscarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscar(99))
                .isInstanceOf(ProductoNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void crearCopiaLosDatosYGuarda() {
        when(repository.saveAndFlush(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto creado = service.crear(datos);

        assertThat(creado.getNombre()).isEqualTo("Mouse");
        assertThat(creado.getCategoria()).isEqualTo("Accesorios");
        assertThat(creado.getPrecio()).isEqualByComparingTo("45000");
        assertThat(creado.getStock()).isEqualTo(50);
    }

    @Test
    void actualizarModificaElProductoExistente() {
        Producto existente = producto(1);
        existente.setStock(0);
        when(repository.findById(1)).thenReturn(Optional.of(existente));
        when(repository.saveAndFlush(existente)).thenReturn(existente);

        Producto actualizado = service.actualizar(1, datos);

        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getStock()).isEqualTo(50);
    }

    @Test
    void actualizarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.actualizar(99, datos)).isInstanceOf(ProductoNotFoundException.class);
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void eliminarBorraElProductoExistente() {
        Producto existente = producto(1);
        when(repository.findById(1)).thenReturn(Optional.of(existente));

        service.eliminar(1);

        verify(repository).delete(existente);
    }

    @Test
    void eliminarLanzaExcepcionSiNoExiste() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.eliminar(99)).isInstanceOf(ProductoNotFoundException.class);
        verify(repository, never()).delete(any());
    }
}

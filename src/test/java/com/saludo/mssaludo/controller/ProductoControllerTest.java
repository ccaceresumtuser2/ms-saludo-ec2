package com.saludo.mssaludo.controller;

import com.saludo.mssaludo.dto.ProductoRequest;
import com.saludo.mssaludo.exception.ProductoNotFoundException;
import com.saludo.mssaludo.model.Producto;
import com.saludo.mssaludo.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Pruebas del controlador con el servicio simulado (mock): solo se prueba la capa web. */
@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    private static final String JSON_VALIDO = """
            {"nombre":"Mouse","categoria":"Accesorios","precio":45000,"stock":50}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private ProductoService service;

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
    void listarResponde200ConLaLista() throws Exception {
        when(service.listar()).thenReturn(List.of(producto(1), producto(2)));

        mvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Mouse"));
    }

    @Test
    void buscarResponde200SiExiste() throws Exception {
        when(service.buscar(1)).thenReturn(producto(1));

        mvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.stock").value(50));
    }

    @Test
    void buscarResponde404SiNoExiste() throws Exception {
        when(service.buscar(99)).thenThrow(new ProductoNotFoundException(99));

        mvc.perform(get("/api/productos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe el producto con id 99"));
    }

    @Test
    void crearResponde201() throws Exception {
        when(service.crear(any(ProductoRequest.class))).thenReturn(producto(10));

        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void crearResponde400SiLosDatosSonInvalidos() throws Exception {
        mvc.perform(post("/api/productos").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Mouse\",\"categoria\":\"Accesorios\",\"precio\":-1,\"stock\":5}"))
                .andExpect(status().isBadRequest());

        verify(service, never()).crear(any());
    }

    @Test
    void actualizarResponde200() throws Exception {
        when(service.actualizar(eq(1), any(ProductoRequest.class))).thenReturn(producto(1));

        mvc.perform(put("/api/productos/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void eliminarResponde204() throws Exception {
        mvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1);
    }

    @Test
    void eliminarResponde404SiNoExiste() throws Exception {
        doThrow(new ProductoNotFoundException(99)).when(service).eliminar(99);

        mvc.perform(delete("/api/productos/99"))
                .andExpect(status().isNotFound());
    }
}

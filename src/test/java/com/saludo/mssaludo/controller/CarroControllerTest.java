package com.saludo.mssaludo.controller;

import com.saludo.mssaludo.dto.CarroRequest;
import com.saludo.mssaludo.exception.CarroNotFoundException;
import com.saludo.mssaludo.model.Carro;
import com.saludo.mssaludo.service.CarroService;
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
@WebMvcTest(CarroController.class)
class CarroControllerTest {

    private static final String JSON_VALIDO = """
            {"marca":"Toyota","modelo":"Corolla","anio":2022,"color":"Blanco",
             "placa":"ABC123","precio":95000000,"kilometraje":25000}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private CarroService service;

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
    void listarResponde200ConLaLista() throws Exception {
        when(service.listar()).thenReturn(List.of(carro(1), carro(2)));

        mvc.perform(get("/api/carros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].marca").value("Toyota"));
    }

    @Test
    void buscarResponde200SiExiste() throws Exception {
        when(service.buscar(1)).thenReturn(carro(1));

        mvc.perform(get("/api/carros/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.placa").value("ABC123"));
    }

    @Test
    void buscarResponde404SiNoExiste() throws Exception {
        when(service.buscar(99)).thenThrow(new CarroNotFoundException(99));

        mvc.perform(get("/api/carros/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe el carro con id 99"));
    }

    @Test
    void crearResponde201() throws Exception {
        when(service.crear(any(CarroRequest.class))).thenReturn(carro(10));

        mvc.perform(post("/api/carros").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void crearResponde400SiElAnioEsInvalido() throws Exception {
        mvc.perform(post("/api/carros").contentType(MediaType.APPLICATION_JSON)
                        .content(JSON_VALIDO.replace("2022", "1800")))
                .andExpect(status().isBadRequest());

        verify(service, never()).crear(any());
    }

    @Test
    void actualizarResponde200() throws Exception {
        when(service.actualizar(eq(1), any(CarroRequest.class))).thenReturn(carro(1));

        mvc.perform(put("/api/carros/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void eliminarResponde204() throws Exception {
        mvc.perform(delete("/api/carros/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1);
    }

    @Test
    void eliminarResponde404SiNoExiste() throws Exception {
        doThrow(new CarroNotFoundException(99)).when(service).eliminar(99);

        mvc.perform(delete("/api/carros/99"))
                .andExpect(status().isNotFound());
    }
}

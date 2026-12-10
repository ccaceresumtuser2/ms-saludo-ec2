package com.saludo.mssaludo.controller;

import com.saludo.mssaludo.dto.EmpleadoRequest;
import com.saludo.mssaludo.exception.EmpleadoNotFoundException;
import com.saludo.mssaludo.model.Empleado;
import com.saludo.mssaludo.service.EmpleadoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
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
@WebMvcTest(EmpleadoController.class)
class EmpleadoControllerTest {

    private static final String JSON_VALIDO = """
            {"nombre":"Ana","apellido":"Gomez","cargo":"Desarrolladora",
             "salario":4500000,"fechaIngreso":"2023-02-15","email":"ana@empresa.com"}
            """;

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private EmpleadoService service;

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
    void listarResponde200ConLaLista() throws Exception {
        when(service.listar()).thenReturn(List.of(empleado(1), empleado(2)));

        mvc.perform(get("/api/empleados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].nombre").value("Ana"));
    }

    @Test
    void buscarResponde200SiExiste() throws Exception {
        when(service.buscar(1)).thenReturn(empleado(1));

        mvc.perform(get("/api/empleados/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fechaIngreso").value("2023-02-15"));
    }

    @Test
    void buscarResponde404SiNoExiste() throws Exception {
        when(service.buscar(99)).thenThrow(new EmpleadoNotFoundException(99));

        mvc.perform(get("/api/empleados/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("No existe el empleado con id 99"));
    }

    @Test
    void crearResponde201() throws Exception {
        when(service.crear(any(EmpleadoRequest.class))).thenReturn(empleado(10));

        mvc.perform(post("/api/empleados").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void crearResponde400SiLosDatosSonInvalidos() throws Exception {
        mvc.perform(post("/api/empleados").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"\",\"email\":\"no-es-email\"}"))
                .andExpect(status().isBadRequest());

        verify(service, never()).crear(any());
    }

    @Test
    void actualizarResponde200() throws Exception {
        when(service.actualizar(eq(1), any(EmpleadoRequest.class))).thenReturn(empleado(1));

        mvc.perform(put("/api/empleados/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    void eliminarResponde204() throws Exception {
        mvc.perform(delete("/api/empleados/1"))
                .andExpect(status().isNoContent());

        verify(service).eliminar(1);
    }

    @Test
    void eliminarResponde404SiNoExiste() throws Exception {
        doThrow(new EmpleadoNotFoundException(99)).when(service).eliminar(99);

        mvc.perform(delete("/api/empleados/99"))
                .andExpect(status().isNotFound());
    }
}

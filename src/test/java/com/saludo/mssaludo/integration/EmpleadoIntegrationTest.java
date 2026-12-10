package com.saludo.mssaludo.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integración: controlador + servicio + repositorio + base de datos H2 en memoria.
 * Cada prueba se revierte al terminar (@Transactional), así no se afectan entre sí.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmpleadoIntegrationTest {

    private static final String URL = "/api/empleados";

    @Autowired
    private MockMvc mvc;

    private String json(String cargo, String email) {
        return """
                {"nombre":"Ana","apellido":"Gomez","cargo":"%s",
                 "salario":4500000,"fechaIngreso":"2023-02-15","email":"%s"}
                """.formatted(cargo, email);
    }

    private int crear(String email) throws Exception {
        String respuesta = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("Desarrolladora", email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(respuesta, "$.id");
    }

    @Test
    void cicloCompletoCrearConsultarActualizarEliminar() throws Exception {
        int id = crear("ana@empresa.com");

        mvc.perform(get(URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana"))
                .andExpect(jsonPath("$.fechaIngreso").value("2023-02-15"));

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").exists());

        mvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content(json("Líder técnica", "ana@empresa.com")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cargo").value("Líder técnica"));

        mvc.perform(delete(URL + "/" + id))
                .andExpect(status().isNoContent());

        mvc.perform(get(URL + "/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearConDatosInvalidosResponde400() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"nombre\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void emailRepetidoResponde409() throws Exception {
        crear("repetido@empresa.com");

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json("Analista", "repetido@empresa.com")))
                .andExpect(status().isConflict());
    }

    @Test
    void actualizarOEliminarUnIdInexistenteResponde404() throws Exception {
        mvc.perform(put(URL + "/999999").contentType(MediaType.APPLICATION_JSON).content(json("Analista", "x@empresa.com")))
                .andExpect(status().isNotFound());

        mvc.perform(delete(URL + "/999999"))
                .andExpect(status().isNotFound());
    }
}

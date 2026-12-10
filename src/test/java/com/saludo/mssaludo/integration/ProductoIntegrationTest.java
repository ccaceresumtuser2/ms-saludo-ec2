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
class ProductoIntegrationTest {

    private static final String URL = "/api/productos";

    @Autowired
    private MockMvc mvc;

    private String json(int stock) {
        return """
                {"nombre":"Mouse","categoria":"Accesorios","precio":45000,"stock":%d}
                """.formatted(stock);
    }

    @Test
    void cicloCompletoCrearConsultarActualizarEliminar() throws Exception {
        String respuesta = mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(50)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int id = JsonPath.read(respuesta, "$.id");

        mvc.perform(get(URL + "/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Mouse"))
                .andExpect(jsonPath("$.stock").value(50));

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + id + ")]").exists());

        mvc.perform(put(URL + "/" + id).contentType(MediaType.APPLICATION_JSON).content(json(5)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(5));

        mvc.perform(delete(URL + "/" + id))
                .andExpect(status().isNoContent());

        mvc.perform(get(URL + "/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void crearConStockNegativoResponde400() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json(-1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void actualizarOEliminarUnIdInexistenteResponde404() throws Exception {
        mvc.perform(put(URL + "/999999").contentType(MediaType.APPLICATION_JSON).content(json(1)))
                .andExpect(status().isNotFound());

        mvc.perform(delete(URL + "/999999"))
                .andExpect(status().isNotFound());
    }
}

package com.saludo.mssaludo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloWorldController {

    @GetMapping("/hello")
    public String hello(@RequestParam(defaultValue = "World") String nombre) {
        return "***Hello " + nombre + " !*** es el bien!ww!";
    }
}

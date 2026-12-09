package com.sena.adso.crm.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PruebaJspControlador {

    @GetMapping("/prueba-jsp")
    public String mostrarResultado() {
        return "resultado";
    }
}
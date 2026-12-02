package com.MiLupita.PuntoDeVenta.controller;

import com.MiLupita.PuntoDeVenta.entity.ConfiguracionNegocio;
import com.MiLupita.PuntoDeVenta.service.ConfiguracionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/configuracion")
public class ConfiguracionController {

    @Autowired
    private ConfiguracionService configuracionService;

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("configuracion", configuracionService.obtener());
        return "configuracion/form";
    }

    @PostMapping
    public String guardar(@ModelAttribute ConfiguracionNegocio configuracion) {
        configuracionService.guardar(configuracion);
        return "redirect:/configuracion";
    }
}

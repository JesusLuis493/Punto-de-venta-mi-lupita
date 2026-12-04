package com.MiLupita.PuntoDeVenta.controller;

import com.MiLupita.PuntoDeVenta.service.PanelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PanelController {

    @Autowired
    private PanelService panelService;

    @GetMapping("/")
    public String panel(Model model) {
        model.addAttribute("ventasHoy", panelService.ventasDeHoy());
        model.addAttribute("totalHoy", panelService.totalVendidoHoy());
        model.addAttribute("topProductos", panelService.topProductosVendidos());
        model.addAttribute("deudores", panelService.deudoresPendientes());
        return "panel";
    }
}

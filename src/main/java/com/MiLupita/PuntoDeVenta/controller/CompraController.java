package com.MiLupita.PuntoDeVenta.controller;

import com.MiLupita.PuntoDeVenta.entity.Compra;
import com.MiLupita.PuntoDeVenta.service.CompraService;
import com.MiLupita.PuntoDeVenta.service.ProveedorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/compras")
public class CompraController {

    @Autowired
    private CompraService compraService;

    @Autowired
    private ProveedorService proveedorService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("compras", compraService.listarTodas());
        return "compras/lista";
    }

    @GetMapping("/nueva")
    public String formularioNueva(Model model) {
        model.addAttribute("compra", new Compra());
        model.addAttribute("proveedores", proveedorService.listarTodos());
        return "compras/form";
    }

    @PostMapping
    public String registrar(@ModelAttribute Compra compra) {
        compraService.registrar(compra);
        return "redirect:/compras";
    }
}

package com.MiLupita.PuntoDeVenta.controller;

import com.MiLupita.PuntoDeVenta.service.InventarioService;
import com.MiLupita.PuntoDeVenta.service.ProductoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/inventario")
public class InventarioController {

    @Autowired
    private InventarioService inventarioService;

    @Autowired
    private ProductoService productoService;

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("movimientos", inventarioService.listarTodos());
        model.addAttribute("productos", productoService.listarTodos());
        return "inventario/lista";
    }

    @PostMapping("/ajuste")
    public String ajustar(@RequestParam Integer idProducto,
                           @RequestParam String tipo,
                           @RequestParam Integer cantidad,
                           Model model) {
        try {
            inventarioService.registrarAjuste(idProducto, tipo, cantidad);
        } catch (IllegalStateException | IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("movimientos", inventarioService.listarTodos());
            model.addAttribute("productos", productoService.listarTodos());
            return "inventario/lista";
        }
        return "redirect:/inventario";
    }
}

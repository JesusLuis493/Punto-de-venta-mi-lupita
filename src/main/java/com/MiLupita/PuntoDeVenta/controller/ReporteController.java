package com.MiLupita.PuntoDeVenta.controller;

import com.MiLupita.PuntoDeVenta.entity.Venta;
import com.MiLupita.PuntoDeVenta.service.ReporteService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    @Autowired
    private ReporteService reporteService;

    @GetMapping
    public String ver(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                       Model model) {
        model.addAttribute("topProductos", reporteService.productosMasVendidos(10));

        if (fechaInicio != null && fechaFin != null) {
            List<Venta> ventas = reporteService.ventasPorRango(fechaInicio, fechaFin);
            model.addAttribute("ventas", ventas);
            model.addAttribute("fechaInicio", fechaInicio);
            model.addAttribute("fechaFin", fechaFin);

            float total = 0f;
            for (Venta v : ventas) {
                if (v.getTotal() != null) {
                    total += v.getTotal();
                }
            }
            model.addAttribute("totalRango", total);
        }

        return "reportes/lista";
    }

    @GetMapping("/ventas/csv")
    public void exportarCsv(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin,
                             HttpServletResponse response) throws Exception {
        List<Venta> ventas = reporteService.ventasPorRango(fechaInicio, fechaFin);

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=ventas_" + fechaInicio + "_a_" + fechaFin + ".csv");

        PrintWriter out = response.getWriter();
        out.println("id,fecha,total,metodo_pago");
        for (Venta v : ventas) {
            out.println(v.getId() + "," + v.getFecha() + "," + v.getTotal() + "," + v.getMetodoPago());
        }
        out.flush();
    }
}

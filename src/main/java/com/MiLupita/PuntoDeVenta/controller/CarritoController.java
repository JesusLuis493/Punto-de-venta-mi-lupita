package com.MiLupita.PuntoDeVenta.controller;

import com.MiLupita.PuntoDeVenta.dto.CarritoItem;
import com.MiLupita.PuntoDeVenta.entity.DetalleVenta;
import com.MiLupita.PuntoDeVenta.entity.Producto;
import com.MiLupita.PuntoDeVenta.entity.Venta;
import com.MiLupita.PuntoDeVenta.repository.DetalleVentaRepository;
import com.MiLupita.PuntoDeVenta.service.ProductoService;
import com.MiLupita.PuntoDeVenta.service.VentaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/venta")
public class CarritoController {

    private static final String SESSION_KEY = "carrito";

    @Autowired
    private ProductoService productoService;

    @Autowired
    private VentaService ventaService;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @SuppressWarnings("unchecked")
    private List<CarritoItem> obtenerCarrito(HttpSession session) {
        List<CarritoItem> carrito = (List<CarritoItem>) session.getAttribute(SESSION_KEY);
        if (carrito == null) {
            carrito = new ArrayList<>();
            session.setAttribute(SESSION_KEY, carrito);
        }
        return carrito;
    }

    @GetMapping
    public String verCarrito(HttpSession session, Model model) {
        List<CarritoItem> carrito = obtenerCarrito(session);
        float subtotal = 0f;
        for (CarritoItem item : carrito) {
            subtotal += item.getSubtotal();
        }
        model.addAttribute("productos", productoService.listarTodos());
        model.addAttribute("carrito", carrito);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("totalEstimado", subtotal * 1.16f);
        return "venta/carrito";
    }

    @PostMapping("/agregar")
    public String agregar(@RequestParam Integer productoId,
                           @RequestParam Integer cantidad,
                           HttpSession session) {

        Producto producto = productoService.buscarPorId(productoId)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: id " + productoId));

        List<CarritoItem> carrito = obtenerCarrito(session);

        for (CarritoItem item : carrito) {
            if (item.getProductoId().equals(productoId)) {
                item.setCantidad(item.getCantidad() + cantidad);
                return "redirect:/venta";
            }
        }

        CarritoItem nuevo = new CarritoItem();
        nuevo.setProductoId(producto.getId());
        nuevo.setNombre(producto.getNombre());
        nuevo.setPrecioUnitario(producto.getPrecioVenta());
        nuevo.setCantidad(cantidad);
        carrito.add(nuevo);

        return "redirect:/venta";
    }

    @PostMapping("/quitar/{index}")
    public String quitar(@PathVariable int index, HttpSession session) {
        List<CarritoItem> carrito = obtenerCarrito(session);
        if (index >= 0 && index < carrito.size()) {
            carrito.remove(index);
        }
        return "redirect:/venta";
    }

    @PostMapping("/cancelar")
    public String cancelar(HttpSession session) {
        session.removeAttribute(SESSION_KEY);
        return "redirect:/venta";
    }

    @PostMapping("/cobrar")
    public String cobrar(@RequestParam Float montoRecibido,
                          @RequestParam String metodoPago,
                          @RequestParam(required = false) String nombreDeudor,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {

        List<CarritoItem> carrito = obtenerCarrito(session);
        if (carrito.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "El carrito está vacío.");
            return "redirect:/venta";
        }

        Venta venta = new Venta();
        venta.setMontoRecibido(montoRecibido);
        venta.setMetodoPago(metodoPago);

        List<DetalleVenta> detalles = new ArrayList<>();
        for (CarritoItem item : carrito) {
            DetalleVenta detalle = new DetalleVenta();
            Producto producto = new Producto();
            producto.setId(item.getProductoId());
            detalle.setProducto(producto);
            detalle.setCantidad(item.getCantidad());
            detalles.add(detalle);
        }

        try {
            Venta ventaGuardada = ventaService.registrarVenta(venta, detalles, montoRecibido, nombreDeudor);
            session.removeAttribute(SESSION_KEY);
            return "redirect:/venta/ticket/" + ventaGuardada.getId();
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/venta";
        }
    }

    @GetMapping("/ticket/{id}")
    public String ticket(@PathVariable Integer id, Model model) {
        Venta venta = ventaService.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Venta no encontrada: id " + id));
        List<DetalleVenta> detalles = detalleVentaRepository.findByVentaId(id);

        model.addAttribute("venta", venta);
        model.addAttribute("detalles", detalles);
        return "venta/ticket";
    }
}

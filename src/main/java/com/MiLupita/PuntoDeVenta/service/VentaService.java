package com.MiLupita.PuntoDeVenta.service;

import com.MiLupita.PuntoDeVenta.entity.DetalleVenta;
import com.MiLupita.PuntoDeVenta.entity.Deudor;
import com.MiLupita.PuntoDeVenta.entity.Producto;
import com.MiLupita.PuntoDeVenta.entity.Venta;
import com.MiLupita.PuntoDeVenta.repository.DeudorRepository;
import com.MiLupita.PuntoDeVenta.repository.DetalleVentaRepository;
import com.MiLupita.PuntoDeVenta.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VentaService {

    // IVA fijo del 16%, tal como lo pide el módulo mínimo de "Punto de venta".
    private static final float IVA = 0.16f;

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    @Autowired
    private DeudorRepository deudorRepository;

    @Autowired
    private ProductoService productoService;

    /**
     * Registra una venta completa: calcula totales, descuenta stock,
     * guarda la venta y sus detalles, y crea un Deudor si el pago fue parcial.
     * Todo dentro de una sola transacción (si algo falla, no queda nada a medias).
     */
    @Transactional
    public Venta registrarVenta(Venta venta, List<DetalleVenta> detalles,
                                 Float montoRecibido, String nombreDeudor) {

        float subtotalProductos = 0f;

        for (DetalleVenta detalle : detalles) {
            Producto producto = productoService.buscarPorId(detalle.getProducto().getId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Producto no encontrado: id " + detalle.getProducto().getId()));

            float precioUnitario = producto.getPrecioVenta();
            float subtotal = precioUnitario * detalle.getCantidad();

            detalle.setPrecioUnitario(precioUnitario);
            detalle.setSubtotal(subtotal);
            subtotalProductos += subtotal;
        }

        float descuento = venta.getDescuento() != null ? venta.getDescuento() : 0f;
        float totalConIva = (subtotalProductos - descuento) * (1 + IVA);

        venta.setFecha(LocalDateTime.now());
        venta.setTotal(totalConIva);
        venta.setMontoRecibido(montoRecibido);

        Venta ventaGuardada = ventaRepository.save(venta);

        for (DetalleVenta detalle : detalles) {
            detalle.setVenta(ventaGuardada);
            detalleVentaRepository.save(detalle);
            productoService.descontarStock(detalle.getProducto().getId(), detalle.getCantidad());
        }

        // Pago incompleto => queda como venta a crédito (Deudor).
        if (montoRecibido < ventaGuardada.getTotal()) {
            Deudor deudor = new Deudor();
            deudor.setVenta(ventaGuardada);
            deudor.setNombre(nombreDeudor != null ? nombreDeudor : "Cliente sin nombre");
            deudor.setMontoPendiente(ventaGuardada.getTotal() - montoRecibido);
            deudorRepository.save(deudor);
        }

        return ventaGuardada;
    }
}

package com.MiLupita.PuntoDeVenta.service;

import com.MiLupita.PuntoDeVenta.entity.MovimientoInventario;
import com.MiLupita.PuntoDeVenta.entity.Producto;
import com.MiLupita.PuntoDeVenta.repository.MovimientoInventarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventarioService {

    @Autowired
    private MovimientoInventarioRepository movimientoRepository;

    @Autowired
    private ProductoService productoService;

    public List<MovimientoInventario> listarTodos() {
        return movimientoRepository.findAll();
    }

    @Transactional
    public void registrarAjuste(Integer idProducto, String tipo, Integer cantidad) {
        if ("ENTRADA".equals(tipo)) {
            productoService.aumentarStock(idProducto, cantidad);
        } else if ("SALIDA".equals(tipo)) {
            productoService.descontarStock(idProducto, cantidad);
        } else {
            throw new IllegalArgumentException("Tipo de movimiento invalido: " + tipo);
        }

        Producto producto = productoService.buscarPorId(idProducto)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado: id " + idProducto));

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProducto(producto);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setFecha(LocalDateTime.now());
        movimientoRepository.save(movimiento);
    }
}

package com.MiLupita.PuntoDeVenta.service;

import com.MiLupita.PuntoDeVenta.entity.Producto;
import com.MiLupita.PuntoDeVenta.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    public Optional<Producto> buscarPorId(Integer id) {
        return productoRepository.findById(id);
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    public void eliminar(Integer id) {
        productoRepository.deleteById(id);
    }

    // Usado por VentaService al registrar una venta.
    public void descontarStock(Integer idProducto, Integer cantidad) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Producto no encontrado: id " + idProducto));

        if (producto.getStock() < cantidad) {
            throw new IllegalStateException(
                    "Stock insuficiente para " + producto.getNombre()
                    + " (disponible: " + producto.getStock() + ", pedido: " + cantidad + ")");
        }

        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
    }

    // Usado por InventarioService para registrar entradas de mercancia.
    public void aumentarStock(Integer idProducto, Integer cantidad) {
        Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Producto no encontrado: id " + idProducto));

        producto.setStock(producto.getStock() + cantidad);
        productoRepository.save(producto);
    }

    public boolean tieneStockBajo(Producto producto) {
        if (producto.getStockMinimo() == null || producto.getStock() == null) {
            return false;
        }
        return producto.getStock() <= producto.getStockMinimo();
    }
}

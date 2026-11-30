package com.MiLupita.PuntoDeVenta.repository;

import com.MiLupita.PuntoDeVenta.entity.DetalleVenta;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DetalleVentaRepository extends JpaRepository<DetalleVenta, Integer> {

    @Query("SELECT d.producto.nombre, SUM(d.cantidad) FROM DetalleVenta d "
         + "GROUP BY d.producto.nombre ORDER BY SUM(d.cantidad) DESC")
    List<Object[]> topProductosVendidos(Pageable pageable);

    List<DetalleVenta> findByVentaId(Integer ventaId);
}

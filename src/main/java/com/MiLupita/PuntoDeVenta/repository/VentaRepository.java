package com.MiLupita.PuntoDeVenta.repository;

import com.MiLupita.PuntoDeVenta.entity.Venta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VentaRepository extends JpaRepository<Venta, Integer> {
}

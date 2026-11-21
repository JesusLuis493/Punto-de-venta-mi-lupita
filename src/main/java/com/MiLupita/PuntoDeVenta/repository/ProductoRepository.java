package com.MiLupita.PuntoDeVenta.repository;

import com.MiLupita.PuntoDeVenta.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
}

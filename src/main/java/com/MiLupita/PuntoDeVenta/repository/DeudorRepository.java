package com.MiLupita.PuntoDeVenta.repository;

import com.MiLupita.PuntoDeVenta.entity.Deudor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DeudorRepository extends JpaRepository<Deudor, Integer> {
}

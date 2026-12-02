package com.MiLupita.PuntoDeVenta.service;

import com.MiLupita.PuntoDeVenta.entity.Venta;
import com.MiLupita.PuntoDeVenta.repository.DetalleVentaRepository;
import com.MiLupita.PuntoDeVenta.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ReporteService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    public List<Venta> ventasPorRango(LocalDate inicio, LocalDate fin) {
        LocalDateTime desde = inicio.atStartOfDay();
        LocalDateTime hasta = fin.atTime(LocalTime.MAX);
        return ventaRepository.findByFechaBetween(desde, hasta);
    }

    public List<Object[]> productosMasVendidos(int limite) {
        return detalleVentaRepository.topProductosVendidos(PageRequest.of(0, limite));
    }
}

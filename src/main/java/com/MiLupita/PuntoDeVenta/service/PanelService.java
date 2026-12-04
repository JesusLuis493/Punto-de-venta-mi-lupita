package com.MiLupita.PuntoDeVenta.service;

import com.MiLupita.PuntoDeVenta.entity.Venta;
import com.MiLupita.PuntoDeVenta.repository.DetalleVentaRepository;
import com.MiLupita.PuntoDeVenta.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import com.MiLupita.PuntoDeVenta.entity.Deudor;
import com.MiLupita.PuntoDeVenta.repository.DeudorRepository;
import org.springframework.data.domain.Sort;

@Service
public class PanelService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private DeudorRepository deudorRepository;

    public List<Deudor> deudoresPendientes() {
        return deudorRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Autowired
    private DetalleVentaRepository detalleVentaRepository;

    public List<Venta> ventasDeHoy() {
        LocalDateTime inicio = LocalDate.now().atStartOfDay();
        LocalDateTime fin = inicio.plusDays(1);
        return ventaRepository.findByFechaBetween(inicio, fin);
    }

    public Float totalVendidoHoy() {
        return ventasDeHoy().stream()
                .map(Venta::getTotal)
                .filter(t -> t != null)
                .reduce(0f, Float::sum);
    }

    public List<Object[]> topProductosVendidos() {
        return detalleVentaRepository.topProductosVendidos(PageRequest.of(0, 3));
    }
}

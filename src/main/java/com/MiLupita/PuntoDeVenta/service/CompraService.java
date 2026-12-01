package com.MiLupita.PuntoDeVenta.service;

import com.MiLupita.PuntoDeVenta.entity.Compra;
import com.MiLupita.PuntoDeVenta.repository.CompraRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CompraService {

    @Autowired
    private CompraRepository compraRepository;

    public List<Compra> listarTodas() {
        return compraRepository.findAll();
    }

    public Compra registrar(Compra compra) {
        compra.setFecha(LocalDateTime.now());
        return compraRepository.save(compra);
    }
}

package com.MiLupita.PuntoDeVenta.config;

import com.MiLupita.PuntoDeVenta.entity.Proveedor;
import com.MiLupita.PuntoDeVenta.repository.ProveedorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class ProveedorConverter implements Converter<String, Proveedor> {

    @Autowired
    private ProveedorRepository proveedorRepository;

    @Override
    public Proveedor convert(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        return proveedorRepository.findById(Integer.parseInt(id)).orElse(null);
    }
}

package com.MiLupita.PuntoDeVenta.service;

import com.MiLupita.PuntoDeVenta.entity.ConfiguracionNegocio;
import com.MiLupita.PuntoDeVenta.repository.ConfiguracionNegocioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConfiguracionService {

    @Autowired
    private ConfiguracionNegocioRepository configuracionRepository;

    // Si no existe la fila (primer arranque), crea una con valores por defecto.
    public ConfiguracionNegocio obtener() {
        return configuracionRepository.findById(1).orElseGet(() -> {
            ConfiguracionNegocio config = new ConfiguracionNegocio();
            config.setId(1);
            config.setNombreNegocio("Mi Lupita");
            config.setImpuestoPorcentaje(16f);
            return configuracionRepository.save(config);
        });
    }

    // Fuerza id=1 siempre, sin importar lo que llegue del formulario:
    // evita que un envio repetido o un bug cree una segunda fila.
    public ConfiguracionNegocio guardar(ConfiguracionNegocio configuracion) {
        configuracion.setId(1);
        return configuracionRepository.save(configuracion);
    }
}

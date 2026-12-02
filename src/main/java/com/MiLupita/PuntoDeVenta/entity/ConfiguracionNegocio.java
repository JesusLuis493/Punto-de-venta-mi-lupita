package com.MiLupita.PuntoDeVenta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "`ConfiguracionNegocio`")
@Getter
@Setter
public class ConfiguracionNegocio {

    @Id
    private Integer id; // siempre 1, tabla de una sola fila

    @Column(name = "`nombreNegocio`")
    private String nombreNegocio;

    @Column(name = "`impuestoPorcentaje`")
    private Float impuestoPorcentaje;
}

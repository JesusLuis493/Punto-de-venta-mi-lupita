package com.MiLupita.PuntoDeVenta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "`MovimientoInventario`")
@Getter
@Setter
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_Productos", nullable = false)
    private Producto producto;

    private String tipo; // "ENTRADA" o "SALIDA"

    private Integer cantidad;

    private LocalDateTime fecha;
}

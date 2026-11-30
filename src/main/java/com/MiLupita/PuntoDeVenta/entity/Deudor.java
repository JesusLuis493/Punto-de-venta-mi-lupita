package com.MiLupita.PuntoDeVenta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "`Deudores`")
@Getter
@Setter
public class Deudor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Deudores")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_Ventas", nullable = false)
    private Venta venta;

    @Column(name = "Nombre", length = 45)
    private String nombre;

    @Column(name = "Monto_pendiente")
    private Float montoPendiente;
}

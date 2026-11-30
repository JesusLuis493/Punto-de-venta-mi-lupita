package com.MiLupita.PuntoDeVenta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "`Proveedores`")
@Getter
@Setter
public class Proveedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id_proveedor")
    private Integer id;

    private String nombre;
    private String direccion;
    private String telefono;
}

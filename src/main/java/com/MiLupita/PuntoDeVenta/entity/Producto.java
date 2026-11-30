package com.MiLupita.PuntoDeVenta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "`Productos`")
@Getter
@Setter
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Productos")
    private Integer id;

    @Column(name = "Nombre", length = 45)
    private String nombre;

    @Column(name = "Costo")
    private Float costo;

    @Column(name = "Stock")
    private Integer stock;

    @Column(name = "Precio_venta")
    private Float precioVenta;

    @Column(name = "categoria", length = 45)
    private String categoria;

    @Column(name = "codigo_barras", length = 45)
    private String codigoBarras;

    @Column(name = "stock_minimo")
    private Integer stockMinimo;
}

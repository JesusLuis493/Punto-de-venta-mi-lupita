package com.MiLupita.PuntoDeVenta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "`Ventas`")
@Getter
@Setter
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_Ventas")
    private Integer id;

    @Column(name = "Fecha")
    private LocalDateTime fecha;

    @Column(name = "Descuento")
    private Float descuento;

    @Column(name = "Total")
    private Float total;

    @Column(name = "Monto_resivido") // typo original de la BD, se respeta el nombre de columna
    private Float montoRecibido;

    @Column(name = "Metodo_pago", length = 20)
    private String metodoPago;
}

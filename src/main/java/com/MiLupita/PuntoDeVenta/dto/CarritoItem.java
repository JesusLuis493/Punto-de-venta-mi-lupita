package com.MiLupita.PuntoDeVenta.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarritoItem {
    private Integer productoId;
    private String nombre;
    private Float precioUnitario;
    private Integer cantidad;

    public Float getSubtotal() {
        if (precioUnitario == null || cantidad == null) return 0f;
        return precioUnitario * cantidad;
    }
}

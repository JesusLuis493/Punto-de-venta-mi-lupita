package com.MiLupita.PuntoDeVenta.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "`Usuarios`")
@Getter
@Setter
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String username;

    private String password; // hash BCrypt, nunca texto plano

    private String rol; // "ADMIN", "CAJERO" o "SUPERVISOR"
}

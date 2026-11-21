package com.MiLupita.PuntoDeVenta.config;

import com.MiLupita.PuntoDeVenta.entity.Usuario;
import com.MiLupita.PuntoDeVenta.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeedConfig {

    @Bean
    public CommandLineRunner seedAdminUser(UsuarioRepository usuarioRepository,
                                            PasswordEncoder passwordEncoder,
                                            @Value("${app.admin.password}") String adminPassword) {
        return args -> {
            if (usuarioRepository.count() == 0) {
                Usuario admin = new Usuario();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRol("ADMIN");
                usuarioRepository.save(admin);
                System.out.println(">>> Usuario admin creado (admin / la contraseña de ADMIN_PASSWORD o 'admin123' por defecto)");
            }
        };
    }
}

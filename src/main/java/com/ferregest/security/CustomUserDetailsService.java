package com.ferregest.security;

import com.ferregest.dao.UsuarioDAO;
import com.ferregest.model.Usuario;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * Servicio de carga de detalles de usuario para Spring Security.
 * Consulta la base de datos a través de UsuarioDAO y mapea la entidad Usuario a UserDetails.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UsuarioDAO usuarioDAO;

    public CustomUserDetailsService() {
        this.usuarioDAO = new UsuarioDAO();
    }

    public CustomUserDetailsService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.trim().isEmpty()) {
            throw new UsernameNotFoundException("El nombre de usuario no puede estar vacío");
        }

        Usuario usuario = usuarioDAO.obtenerPorUsername(username.trim());
        if (usuario == null) {
            throw new UsernameNotFoundException("Usuario no encontrado en la base de datos: " + username);
        }

        if (!usuario.isActivo()) {
            throw new UsernameNotFoundException("El usuario está inactivo en el sistema: " + username);
        }

        String rolNombre = (usuario.getRol() != null && usuario.getRol().getNombre() != null)
                ? usuario.getRol().getNombre().trim()
                : "ROLE_VENDEDOR";

        // Asegurar que el nombre de rol tenga el prefijo 'ROLE_' requerido por hasRole en Spring Security
        if (!rolNombre.startsWith("ROLE_")) {
            rolNombre = "ROLE_" + rolNombre;
        }

        List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority(rolNombre));

        return new User(
                usuario.getUsername(),
                usuario.getPassword(),
                usuario.isActivo(), // enabled
                true,               // accountNonExpired
                true,               // credentialsNonExpired
                true,               // accountNonLocked
                authorities
        );
    }
}

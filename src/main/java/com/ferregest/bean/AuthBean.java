package com.ferregest.bean;

import com.ferregest.dao.UsuarioDAO;
import com.ferregest.model.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import javax.annotation.PostConstruct;
import javax.enterprise.context.SessionScoped;
import javax.faces.context.ExternalContext;
import javax.faces.context.FacesContext;
import javax.inject.Named;
import java.io.IOException;
import java.io.Serializable;

/**
 * Managed Bean de sesión CDI (@Named, @SessionScoped) para la gestión del usuario autenticado en JSF.
 * Proporciona métodos de consulta sobre el usuario actual, roles (ROLE_ADMIN, ROLE_VENDEDOR)
 * y mecanismo de cierre de sesión seguro.
 */
@Named("authBean")
@SessionScoped
public class AuthBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private transient UsuarioDAO usuarioDAO = new UsuarioDAO();
    private Usuario usuarioActual;

    @PostConstruct
    public void init() {
        recargarUsuario();
    }

    /**
     * Sincroniza la información del usuario en sesión con la base de datos a partir del Authentication de Spring Security.
     */
    public void recargarUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            if (usuarioDAO == null) {
                usuarioDAO = new UsuarioDAO();
            }
            this.usuarioActual = usuarioDAO.obtenerPorUsername(auth.getName());
        } else {
            this.usuarioActual = null;
        }
    }

    /**
     * Retorna el nombre de usuario (username) del usuario autenticado.
     */
    public String getUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            return auth.getName();
        }
        return usuarioActual != null ? usuarioActual.getUsername() : "";
    }

    /**
     * Retorna el nombre completo y username del usuario en sesión para mostrar en cabecera/sidebar.
     * Ejemplo: "Administrador General (admin)"
     */
    public String getUsuarioAutenticado() {
        if (usuarioActual == null) {
            recargarUsuario();
        }
        if (usuarioActual != null) {
            return usuarioActual.getNombreCompleto() + " (" + usuarioActual.getUsername() + ")";
        }
        String un = getUsername();
        return un.isEmpty() ? "Invitado" : un;
    }

    /**
     * Retorna el nombre completo del usuario.
     */
    public String getNombreCompleto() {
        if (usuarioActual == null) {
            recargarUsuario();
        }
        return usuarioActual != null ? usuarioActual.getNombreCompleto() : getUsername();
    }

    /**
     * Retorna el identificador del rol asignado (ej: "ROLE_ADMIN", "ROLE_VENDEDOR").
     */
    public String getRol() {
        if (usuarioActual == null) {
            recargarUsuario();
        }
        if (usuarioActual != null && usuarioActual.getRol() != null) {
            return usuarioActual.getRol().getNombre();
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            for (GrantedAuthority ga : auth.getAuthorities()) {
                return ga.getAuthority();
            }
        }
        return "";
    }

    /**
     * Retorna true si el usuario actual posee el rol de Administrador (ROLE_ADMIN).
     */
    public boolean isEsAdmin() {
        String rol = getRol();
        if ("ROLE_ADMIN".equalsIgnoreCase(rol) || "ADMIN".equalsIgnoreCase(rol)) {
            return true;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            return auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_ADMIN".equalsIgnoreCase(a.getAuthority())
                                || "ADMIN".equalsIgnoreCase(a.getAuthority()));
        }
        return false;
    }

    /**
     * Retorna true si el usuario actual posee el rol de Vendedor (ROLE_VENDEDOR).
     */
    public boolean isEsVendedor() {
        String rol = getRol();
        if ("ROLE_VENDEDOR".equalsIgnoreCase(rol) || "VENDEDOR".equalsIgnoreCase(rol)) {
            return true;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            return auth.getAuthorities().stream()
                    .anyMatch(a -> "ROLE_VENDEDOR".equalsIgnoreCase(a.getAuthority())
                                || "VENDEDOR".equalsIgnoreCase(a.getAuthority()));
        }
        return false;
    }

    /**
     * Retorna true si existe una sesión activa y autenticada.
     */
    public boolean isAutenticado() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName());
    }

    /**
     * Cierra la sesión del usuario invalidando la sesión HTTP, limpiando el SecurityContextHolder
     * y redirigiendo a la pantalla de login con el parámetro logout=true.
     */
    public void logout() {
        try {
            FacesContext facesContext = FacesContext.getCurrentInstance();
            ExternalContext externalContext = facesContext.getExternalContext();
            SecurityContextHolder.clearContext();
            externalContext.invalidateSession();
            externalContext.redirect(externalContext.getRequestContextPath() + "/login.xhtml?logout=true");
        } catch (IOException e) {
            System.err.println("Error al redirigir durante el logout: " + e.getMessage());
        }
    }

    public Usuario getUsuario() {
        if (usuarioActual == null) {
            recargarUsuario();
        }
        return usuarioActual;
    }
}

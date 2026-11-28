package com.ferregest.security;

import com.ferregest.bean.AuthBean;
import com.ferregest.model.Rol;
import com.ferregest.model.Usuario;
import com.ferregest.util.PasswordUtil;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Módulo de Seguridad y Autenticación (Fase 4)")
public class SecurityAuthTest {

    @Test
    @DisplayName("PasswordUtil: Debe generar hashes BCrypt válidos ($2a$10$) y verificar contraseñas")
    void testPasswordUtilHashAndVerify() {
        String rawPassword = "admin123";
        String hash = PasswordUtil.hash(rawPassword);

        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$10$"), "El hash debe tener prefijo BCrypt $2a$10$");
        assertTrue(PasswordUtil.verify(rawPassword, hash), "La contraseña original debe coincidir con el hash");
        assertTrue(PasswordUtil.checkPassword(rawPassword, hash), "checkPassword debe ser coherente");
        assertTrue(PasswordUtil.matches(rawPassword, hash), "matches debe ser coherente");

        // Contraseña incorrecta
        assertFalse(PasswordUtil.verify("wrongpassword", hash), "Una contraseña errónea no debe coincidir");

        // Manejo de nulos
        assertNull(PasswordUtil.hash(null));
        assertFalse(PasswordUtil.verify(null, hash));
        assertFalse(PasswordUtil.verify(rawPassword, null));
    }

    @Test
    @DisplayName("Rol Entity: Debe instanciarse y gestionar sus propiedades correctamente")
    void testRolEntity() {
        Rol rolAdmin = new Rol(1, "ROLE_ADMIN", "Administrador total");
        assertEquals(1, rolAdmin.getId());
        assertEquals("ROLE_ADMIN", rolAdmin.getNombre());
        assertEquals("Administrador total", rolAdmin.getDescripcion());

        Rol rolVendedor = new Rol("ROLE_VENDEDOR", "Vendedor");
        assertEquals("ROLE_VENDEDOR", rolVendedor.getNombre());

        Rol rolClone = new Rol(1, "ROLE_ADMIN", "Otro texto");
        assertEquals(rolAdmin, rolClone);
        assertEquals(rolAdmin.hashCode(), rolClone.hashCode());
        assertTrue(rolAdmin.toString().contains("ROLE_ADMIN"));
    }

    @Test
    @DisplayName("Usuario Entity: Debe instanciarse con rol y validar atributos")
    void testUsuarioEntity() {
        Rol rol = new Rol(1, "ROLE_ADMIN", "Administrador");
        String passwordHashed = PasswordUtil.hash("admin123");
        Usuario usuario = new Usuario("admin", passwordHashed, "Administrador Sistema", rol, true);

        assertEquals("admin", usuario.getUsername());
        assertEquals(passwordHashed, usuario.getPassword());
        assertEquals("Administrador Sistema", usuario.getNombreCompleto());
        assertEquals(rol, usuario.getRol());
        assertTrue(usuario.isActivo());

        usuario.setId(10);
        assertEquals(10, usuario.getId());

        Usuario usuario2 = new Usuario();
        usuario2.setId(10);
        assertEquals(usuario, usuario2);
        assertEquals(usuario.hashCode(), usuario2.hashCode());
        assertTrue(usuario.toString().contains("admin"));
    }

    @Test
    @DisplayName("CustomUserDetailsService: Debe lanzar excepción si el usuario está vacío")
    void testCustomUserDetailsServiceValidation() {
        CustomUserDetailsService service = new CustomUserDetailsService();
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername(""));
        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername(null));
    }

    @Test
    @DisplayName("AuthBean: Debe reportar estado no autenticado por defecto")
    void testAuthBeanSinSesion() {
        AuthBean authBean = new AuthBean();
        assertNotNull(authBean);
        assertFalse(authBean.isAutenticado(), "Sin sesión de Spring Security no debe estar autenticado");
        assertFalse(authBean.isEsAdmin());
        assertFalse(authBean.isEsVendedor());
        assertEquals("Invitado", authBean.getUsuarioAutenticado());
    }
}

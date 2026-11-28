package com.ferregest.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * Utilidad para el cifrado y verificación de contraseñas mediante BCrypt (Spring Security Crypto).
 * Utiliza un factor de trabajo (work factor / strength) de 10.
 */
public class PasswordUtil {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder(10);

    private PasswordUtil() {
        // Constructor privado para clase utilitaria
    }

    /**
     * Hashea una contraseña en texto plano utilizando BCrypt con salt automático.
     *
     * @param rawPassword Contraseña en texto plano
     * @return Hash BCrypt ($2a$10$...) o null si la entrada es nula
     */
    public static String hash(String rawPassword) {
        if (rawPassword == null) {
            return null;
        }
        return ENCODER.encode(rawPassword);
    }

    /**
     * Alias de hash(rawPassword) para compatibilidad.
     *
     * @param rawPassword Contraseña en texto plano
     * @return Hash BCrypt
     */
    public static String hashPassword(String rawPassword) {
        return hash(rawPassword);
    }

    /**
     * Verifica si una contraseña en texto plano coincide con el hash BCrypt almacenado.
     *
     * @param rawPassword Contraseña en texto plano enviada por el usuario
     * @param hashedPassword Hash BCrypt almacenado en la base de datos
     * @return true si coincide, false en caso contrario
     */
    public static boolean verify(String rawPassword, String hashedPassword) {
        if (rawPassword == null || hashedPassword == null) {
            return false;
        }
        return ENCODER.matches(rawPassword, hashedPassword);
    }

    /**
     * Alias de verify para compatibilidad con distintos estilos de llamada.
     */
    public static boolean checkPassword(String rawPassword, String hashedPassword) {
        return verify(rawPassword, hashedPassword);
    }

    /**
     * Alias de verify para compatibilidad.
     */
    public static boolean matches(String rawPassword, String hashedPassword) {
        return verify(rawPassword, hashedPassword);
    }

    /**
     * Obtiene la instancia subyacente de BCryptPasswordEncoder para configuración de Spring Security.
     *
     * @return Instancia singleton de BCryptPasswordEncoder
     */
    public static BCryptPasswordEncoder getEncoder() {
        return ENCODER;
    }

    /**
     * Método main para generar hashes desde consola si es necesario.
     */
    public static void main(String[] args) {
        String adminHash = hash("admin123");
        String vendedorHash = hash("vendedor123");
        System.out.println("admin123 hash: " + adminHash);
        System.out.println("vendedor123 hash: " + vendedorHash);
        System.out.println("admin verify: " + verify("admin123", adminHash));
        System.out.println("vendedor verify: " + verify("vendedor123", vendedorHash));
    }
}

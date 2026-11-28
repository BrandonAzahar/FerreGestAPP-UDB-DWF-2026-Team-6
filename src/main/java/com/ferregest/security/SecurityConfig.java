package com.ferregest.security;

import com.ferregest.util.PasswordUtil;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuración central de Spring Security para FerreGest (DWF - Fase 4).
 * Gestiona el control de acceso basado en roles (ROLE_ADMIN, ROLE_VENDEDOR),
 * protege las pantallas JSF, permite acceso total a la API REST JAX-RS y evita
 * bloqueos de CSRF en peticiones AJAX de JSF.
 */
@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(prePostEnabled = true, securedEnabled = true)
@ComponentScan(basePackages = {"com.ferregest.security"})
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Bean
    public UserDetailsService userDetailsServiceBean() {
        return new CustomUserDetailsService();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordUtil.getEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsServiceBean())
            .passwordEncoder(passwordEncoder());
    }

    /**
     * Excluye del filtro de Spring Security los recursos estáticos y los endpoints REST (/api/**).
     * Esto garantiza que los clientes externos (Postman, Frontend JS, App móvil) consuman la API
     * sin interferencia de sesiones o filtros de formulario.
     */
    @Override
    public void configure(WebSecurity web) {
        web.ignoring().antMatchers(
                "/api/**",
                "/cliente/**",
                "/resources/**",
                "/javax.faces.resource/**",
                "/css/**",
                "/favicon.ico"
        );
    }

    /**
     * Configura las reglas de autorización, formulario de login, logout y protección de sesiones.
     */
    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            // Deshabilitar CSRF para evitar conflictos con JSF AJAX y peticiones REST
            .csrf().disable()

            // Control de cabeceras para permitir componentes embebidos/dialogs de JSF
            .headers()
                .frameOptions().sameOrigin()
            .and()

            // Reglas de autorización de URLs
            .authorizeRequests()
                // Recursos públicos y pantalla de autenticación
                .antMatchers(
                        "/login.xhtml",
                        "/cliente/**",
                        "/resources/**",
                        "/javax.faces.resource/**",
                        "/css/**",
                        "/api/**"
                ).permitAll()

                // Gestión de usuarios y configuración restringida a Administrador
                .antMatchers(
                        "/usuarios.xhtml",
                        "/usuarios/**",
                        "/admin/**"
                ).hasRole("ADMIN")

                // Pantallas operativas del sistema requieren estar autenticado
                .antMatchers(
                        "/index.xhtml",
                        "/productos.xhtml",
                        "/categorias.xhtml",
                        "/reportes.xhtml",
                        "/productos/**",
                        "/categorias/**"
                ).authenticated()

                // Cualquier otra pantalla interna requiere autenticación
                .anyRequest().authenticated()
            .and()

            // Formulario de inicio de sesión
            .formLogin()
                .loginPage("/login.xhtml")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/index.xhtml", true)
                .failureUrl("/login.xhtml?error=true")
                .usernameParameter("username")
                .passwordParameter("password")
                .permitAll()
            .and()

            // Cierre de sesión
            .logout()
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login.xhtml?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll();
    }
}

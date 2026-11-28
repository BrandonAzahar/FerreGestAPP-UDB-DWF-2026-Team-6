package com.ferregest.dao;

import com.ferregest.model.Usuario;
import com.ferregest.util.JPAUtil;
import com.ferregest.util.PasswordUtil;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para la entidad Usuario utilizando JPA / Hibernate y BCrypt.
 */
public class UsuarioDAO {

    /**
     * Obtiene la lista completa de usuarios ordenados por ID.
     *
     * @return Lista de usuarios
     */
    public List<Usuario> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Usuario> query = em.createQuery(
                    "SELECT u FROM Usuario u JOIN FETCH u.rol ORDER BY u.id ASC", Usuario.class);
            return query.getResultList();
        } catch (Exception e) {
            System.err.println("Error al listar usuarios con JPA: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Busca un usuario por su clave primaria (ID).
     *
     * @param id Identificador del usuario
     * @return Usuario encontrado o null si no existe
     */
    public Usuario obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Usuario.class, id);
        } catch (Exception e) {
            System.err.println("Error al obtener usuario por ID con JPA: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Busca un usuario por su nombre de usuario único (username).
     *
     * @param username Nombre de usuario a buscar (insensible a mayúsculas/minúsculas)
     * @return Usuario encontrado o null si no existe
     */
    public Usuario obtenerPorUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Usuario> query = em.createQuery(
                    "SELECT u FROM Usuario u JOIN FETCH u.rol WHERE LOWER(TRIM(u.username)) = :username", Usuario.class);
            query.setParameter("username", username.trim().toLowerCase());
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            System.err.println("Error al obtener usuario por username con JPA: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Autentica un usuario verificando que exista, esté activo y que la contraseña en texto
     * plano coincida con el hash BCrypt almacenado.
     *
     * @param username Nombre de usuario
     * @param rawPassword Contraseña en texto plano
     * @return Entidad Usuario autenticado o null si las credenciales son inválidas o el usuario está inactivo
     */
    public Usuario autenticar(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return null;
        }
        Usuario usuario = obtenerPorUsername(username);
        if (usuario == null || !usuario.isActivo()) {
            return null;
        }
        if (PasswordUtil.verify(rawPassword, usuario.getPassword())) {
            return usuario;
        }
        return null;
    }

    /**
     * Inserta un nuevo usuario en la base de datos.
     * Si la contraseña no está previamente hasheada en formato BCrypt ($2a$), la hashea automáticamente.
     *
     * @param usuario Entidad Usuario a persistir
     * @return true si la inserción fue exitosa, false en caso contrario
     */
    public boolean insertar(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        // Asegurar que la contraseña esté cifrada con BCrypt
        if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$") && !usuario.getPassword().startsWith("$2b$")) {
            usuario.setPassword(PasswordUtil.hash(usuario.getPassword()));
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(usuario);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error al insertar usuario en JPA: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Actualiza los datos de un usuario existente.
     * Si la contraseña fue modificada y no está hasheada con BCrypt, se hashea antes de guardar.
     *
     * @param usuario Entidad Usuario con datos actualizados
     * @return true si la actualización fue exitosa, false en caso contrario
     */
    public boolean actualizar(Usuario usuario) {
        if (usuario == null) {
            return false;
        }
        // Si la contraseña fue cambiada a texto plano, la ciframos
        if (usuario.getPassword() != null && !usuario.getPassword().startsWith("$2a$") && !usuario.getPassword().startsWith("$2b$")) {
            usuario.setPassword(PasswordUtil.hash(usuario.getPassword()));
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(usuario);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error al actualizar usuario en JPA: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Desactiva (baja lógica) a un usuario por su ID.
     *
     * @param id Identificador del usuario
     * @return true si se desactivó correctamente
     */
    public boolean desactivar(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Usuario u = em.find(Usuario.class, id);
            if (u != null) {
                u.setActivo(false);
                em.merge(u);
            }
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error al desactivar usuario en JPA: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Verifica si un username ya existe para otro usuario (validación en formularios).
     *
     * @param username Nombre de usuario a comprobar
     * @param excluirId ID del usuario que se está editando (0 si es nuevo)
     * @return true si ya existe otro usuario con ese username
     */
    public boolean existeUsername(String username, int excluirId) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                    "SELECT COUNT(u) FROM Usuario u WHERE LOWER(TRIM(u.username)) = :username AND u.id <> :id", Long.class)
                    .setParameter("username", username.trim().toLowerCase())
                    .setParameter("id", excluirId)
                    .getSingleResult();
            return count != null && count > 0;
        } catch (Exception e) {
            System.err.println("Error al verificar existencia de username: " + e.getMessage());
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}

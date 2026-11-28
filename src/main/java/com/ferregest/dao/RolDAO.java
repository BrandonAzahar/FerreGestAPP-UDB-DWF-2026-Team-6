package com.ferregest.dao;

import com.ferregest.model.Rol;
import com.ferregest.util.JPAUtil;

import javax.persistence.EntityManager;
import javax.persistence.EntityTransaction;
import javax.persistence.NoResultException;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) para la entidad Rol utilizando JPA / Hibernate.
 */
public class RolDAO {

    /**
     * Obtiene la lista completa de roles ordenados por ID.
     *
     * @return Lista de roles
     */
    public List<Rol> listar() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Rol> query = em.createQuery("SELECT r FROM Rol r ORDER BY r.id ASC", Rol.class);
            return query.getResultList();
        } catch (Exception e) {
            System.err.println("Error al listar roles con JPA: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Busca un rol por su ID de clave primaria.
     *
     * @param id Identificador del rol
     * @return Entidad Rol o null si no se encuentra
     */
    public Rol obtenerPorId(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Rol.class, id);
        } catch (Exception e) {
            System.err.println("Error al obtener rol por ID con JPA: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Busca un rol por su nombre único (ej: "ROLE_ADMIN", "ROLE_VENDEDOR").
     *
     * @param nombre Nombre del rol
     * @return Entidad Rol encontrada o null si no existe
     */
    public Rol obtenerPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return null;
        }
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Rol> query = em.createQuery(
                    "SELECT r FROM Rol r WHERE LOWER(TRIM(r.nombre)) = :nombre", Rol.class);
            query.setParameter("nombre", nombre.trim().toLowerCase());
            return query.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } catch (Exception e) {
            System.err.println("Error al obtener rol por nombre con JPA: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Inserta un nuevo rol en la base de datos dentro de una transacción.
     *
     * @param rol Objeto Rol a persistir
     * @return true si la inserción fue exitosa, false en caso contrario
     */
    public boolean insertar(Rol rol) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(rol);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error al insertar rol en JPA: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Actualiza un rol existente.
     *
     * @param rol Objeto Rol con cambios
     * @return true si se actualizó con éxito, false en caso contrario
     */
    public boolean actualizar(Rol rol) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(rol);
            tx.commit();
            return true;
        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            System.err.println("Error al actualizar rol en JPA: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}

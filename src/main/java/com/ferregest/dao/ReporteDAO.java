package com.ferregest.dao;

import com.ferregest.dto.CategoriaReporteDTO;
import com.ferregest.dto.ProductoDTO;
import com.ferregest.dto.ReporteInventarioDTO;
import com.ferregest.model.Producto;
import com.ferregest.util.JPAUtil;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object (DAO) especializado en Reportes de Inventario y Métricas Analíticas.
 * Utiliza JPA y consultas optimizadas en JPQL para agregaciones y monitoreo de stock en FerreGest.
 */
public class ReporteDAO {

    /**
     * Límite predeterminado para clasificar productos con stock bajo o crítico.
     */
    public static final int LIMITE_STOCK_BAJO_DEFECTO = 15;

    /**
     * Genera un reporte integral de inventario calculando métricas consolidadas,
     * productos en estado crítico de stock y desglose económico por categorías.
     *
     * @return DTO consolidado con métricas y listados detallados
     */
    public ReporteInventarioDTO obtenerResumenInventario() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // 1. Total de productos registrados
            Long totalProductos = em.createQuery("SELECT COUNT(p) FROM Producto p", Long.class)
                    .getSingleResult();
            if (totalProductos == null) {
                totalProductos = 0L;
            }

            // 2. Total de categorías existentes
            Long totalCategorias = em.createQuery("SELECT COUNT(c) FROM Categoria c", Long.class)
                    .getSingleResult();
            if (totalCategorias == null) {
                totalCategorias = 0L;
            }

            // 3. Total de unidades físicas en stock
            Long totalStockUnidades = em.createQuery("SELECT COALESCE(SUM(p.stock), 0L) FROM Producto p", Long.class)
                    .getSingleResult();
            if (totalStockUnidades == null) {
                totalStockUnidades = 0L;
            }

            // 4. Valorización económica total del inventario (precio * stock)
            Double valorTotalInventario = em.createQuery("SELECT COALESCE(SUM(p.precio * p.stock), 0.0) FROM Producto p", Double.class)
                    .getSingleResult();
            if (valorTotalInventario == null) {
                valorTotalInventario = 0.0;
            }

            // 5. Total de productos con stock bajo (< 15)
            Long totalStockBajo = em.createQuery("SELECT COUNT(p) FROM Producto p WHERE p.stock < :limite", Long.class)
                    .setParameter("limite", LIMITE_STOCK_BAJO_DEFECTO)
                    .getSingleResult();
            if (totalStockBajo == null) {
                totalStockBajo = 0L;
            }

            // Obtener listas de apoyo detalladas
            List<ProductoDTO> productosStockBajo = obtenerProductosStockBajo(LIMITE_STOCK_BAJO_DEFECTO);
            List<CategoriaReporteDTO> desgloseCategorias = obtenerDesglosePorCategoria();

            return new ReporteInventarioDTO(
                    totalProductos,
                    totalCategorias,
                    valorTotalInventario,
                    totalStockUnidades,
                    totalStockBajo,
                    productosStockBajo,
                    desgloseCategorias
            );
        } catch (Exception e) {
            System.err.println("Error al obtener resumen de inventario con JPA: " + e.getMessage());
            e.printStackTrace();
            return new ReporteInventarioDTO();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Consulta los productos cuyo stock se encuentra por debajo del umbral especificado,
     * ordenados de menor a mayor stock para priorizar reabastecimiento.
     *
     * @param limite Umbral numérico de stock (por defecto 15 si es <= 0)
     * @return Lista de DTOs de productos en stock bajo o crítico
     */
    public List<ProductoDTO> obtenerProductosStockBajo(int limite) {
        int limiteEfectivo = (limite > 0) ? limite : LIMITE_STOCK_BAJO_DEFECTO;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Producto> query = em.createQuery(
                    "SELECT p FROM Producto p LEFT JOIN FETCH p.categoria " +
                    "WHERE p.stock < :limite " +
                    "ORDER BY p.stock ASC, p.nombre ASC",
                    Producto.class
            );
            query.setParameter("limite", limiteEfectivo);
            List<Producto> productos = query.getResultList();

            List<ProductoDTO> dtoList = new ArrayList<>();
            for (Producto p : productos) {
                String catNombre = (p.getCategoria() != null && p.getCategoria().getNombre() != null)
                        ? p.getCategoria().getNombre()
                        : "Sin Categoría";
                dtoList.add(new ProductoDTO(
                        p.getId(),
                        p.getNombre(),
                        p.getDescripcion(),
                        p.getPrecio(),
                        p.getStock(),
                        p.getCategoriaId(),
                        catNombre
                ));
            }
            return dtoList;
        } catch (Exception e) {
            System.err.println("Error al obtener productos con stock bajo con JPA: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Obtiene las entidades Producto directas con stock bajo o crítico.
     * Útil para vistas o componentes que requieran la entidad JPA completa.
     *
     * @param limite Umbral numérico de stock
     * @return Lista de entidades Producto
     */
    public List<Producto> obtenerProductosStockBajoEntidades(int limite) {
        int limiteEfectivo = (limite > 0) ? limite : LIMITE_STOCK_BAJO_DEFECTO;
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Producto> query = em.createQuery(
                    "SELECT p FROM Producto p LEFT JOIN FETCH p.categoria " +
                    "WHERE p.stock < :limite " +
                    "ORDER BY p.stock ASC, p.nombre ASC",
                    Producto.class
            );
            query.setParameter("limite", limiteEfectivo);
            return query.getResultList();
        } catch (Exception e) {
            System.err.println("Error al obtener entidades de productos con stock bajo: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }

    /**
     * Realiza un desglose agrupado por categoría calculando la cantidad de productos asociados
     * y el valor económico total de inventario en cada una.
     *
     * @return Lista de DTOs con el análisis por categoría
     */
    public List<CategoriaReporteDTO> obtenerDesglosePorCategoria() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // JPQL agrupando por categoría con count y suma de valor (precio * stock)
            String jpql = "SELECT c.id, c.nombre, COUNT(p.id), COALESCE(SUM(p.precio * p.stock), 0.0) " +
                          "FROM Categoria c LEFT JOIN c.productos p " +
                          "GROUP BY c.id, c.nombre " +
                          "ORDER BY COUNT(p.id) DESC, c.nombre ASC";

            List<Object[]> resultados = em.createQuery(jpql, Object[].class).getResultList();
            List<CategoriaReporteDTO> lista = new ArrayList<>();

            for (Object[] fila : resultados) {
                Integer catId = (fila[0] != null) ? ((Number) fila[0]).intValue() : null;
                String catNombre = (fila[1] != null) ? fila[1].toString() : "Sin Categoría";
                long cantidad = (fila[2] != null) ? ((Number) fila[2]).longValue() : 0L;
                double valor = (fila[3] != null) ? ((Number) fila[3]).doubleValue() : 0.0;
                lista.add(new CategoriaReporteDTO(catId, catNombre, cantidad, valor));
            }

            // Verificar productos sin categoría asignada para incluir en el reporte
            TypedQuery<Object[]> unassignedQuery = em.createQuery(
                    "SELECT COUNT(p.id), COALESCE(SUM(p.precio * p.stock), 0.0) " +
                    "FROM Producto p WHERE p.categoria IS NULL",
                    Object[].class
            );
            List<Object[]> unassignedList = unassignedQuery.getResultList();
            if (!unassignedList.isEmpty()) {
                Object[] unassigned = unassignedList.get(0);
                long countSinCat = (unassigned[0] != null) ? ((Number) unassigned[0]).longValue() : 0L;
                double valorSinCat = (unassigned[1] != null) ? ((Number) unassigned[1]).doubleValue() : 0.0;
                if (countSinCat > 0) {
                    lista.add(new CategoriaReporteDTO(null, "Sin Categoría", countSinCat, valorSinCat));
                }
            }

            return lista;
        } catch (Exception e) {
            System.err.println("Error al obtener desglose por categoría con JPA: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        } finally {
            if (em != null && em.isOpen()) {
                em.close();
            }
        }
    }
}

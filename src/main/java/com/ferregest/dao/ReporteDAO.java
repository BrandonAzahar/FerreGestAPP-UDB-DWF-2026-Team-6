package com.ferregest.dao;

import com.ferregest.dto.CategoriaReporteDTO;
import com.ferregest.dto.ProductoDTO;
import com.ferregest.dto.ReporteCompraDTO;
import com.ferregest.dto.ReporteInventarioDTO;
import com.ferregest.util.ConexionDB;

import java.io.InputStream;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class ReporteDAO {

    private Connection abrirConexion() throws Exception {
        String[] nombresMetodo = {
                "getConexion", "getConnection", "obtenerConexion",
                "getInstance", "conectar", "getCon"
        };

        for (String nombre : nombresMetodo) {
            try {
                Method metodo = ConexionDB.class.getMethod(nombre);
                Object resultado = metodo.invoke(null);
                if (resultado instanceof Connection) {
                    return (Connection) resultado;
                }
                if (resultado != null) {
                    for (String subNombre : new String[]{"getConexion", "getConnection", "obtenerConexion"}) {
                        try {
                            Method subMetodo = resultado.getClass().getMethod(subNombre);
                            Object connObj = subMetodo.invoke(resultado);
                            if (connObj instanceof Connection) {
                                return (Connection) connObj;
                            }
                        } catch (NoSuchMethodException ignored) {
                        }
                    }
                }
            } catch (NoSuchMethodException ignored) {
            }
        }

        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (input != null) {
                props.load(input);
            }
        }

        String url = props.getProperty("db.url",
                props.getProperty("jdbc.url", "jdbc:mysql://localhost:3306/ferregest?useSSL=false&serverTimezone=UTC"));
        String user = props.getProperty("db.user",
                props.getProperty("jdbc.username", props.getProperty("db.username", "root")));
        String password = props.getProperty("db.password",
                props.getProperty("jdbc.password", ""));
        String driver = props.getProperty("db.driver",
                props.getProperty("jdbc.driver", "com.mysql.cj.jdbc.Driver"));

        if (driver != null && !driver.trim().isEmpty()) {
            try {
                Class.forName(driver.trim());
            } catch (ClassNotFoundException ignored) {
            }
        }

        Connection conn = DriverManager.getConnection(url, user, password);
        if (conn == null) {
            throw new SQLException("No se pudo establecer conexión a la base de datos.");
        }
        return conn;
    }

    public ReporteInventarioDTO obtenerResumenInventario() {
        ReporteInventarioDTO resumen = new ReporteInventarioDTO();

        String sqlResumen =
                "SELECT " +
                        "  (SELECT COUNT(*) FROM productos) AS total_productos, " +
                        "  (SELECT COUNT(*) FROM categorias) AS total_categorias, " +
                        "  COALESCE(SUM(stock), 0) AS total_stock, " +
                        "  COALESCE(SUM(precio * stock), 0) AS valor_total " +
                        "FROM productos";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sqlResumen);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                resumen.setTotalProductos(rs.getLong("total_productos"));
                resumen.setTotalCategorias(rs.getLong("total_categorias"));
                resumen.setTotalStockUnidades(rs.getLong("total_stock"));
                resumen.setValorTotalInventario(rs.getDouble("valor_total"));
            }
        } catch (Exception e) {
            System.err.println("Error al obtener métricas generales de inventario: " + e.getMessage());
            e.printStackTrace();
        }

        List<ProductoDTO> stockBajo = obtenerProductosStockBajo(15);
        List<CategoriaReporteDTO> desglose = obtenerDesglosePorCategoria();

        resumen.setProductosStockBajo(stockBajo);
        resumen.setTotalStockBajo(stockBajo.size());
        resumen.setDesgloseCategorias(desglose);

        return resumen;
    }

    public List<ProductoDTO> obtenerProductosStockBajo(int limite) {
        List<ProductoDTO> lista = new ArrayList<>();
        int umbral = (limite > 0) ? limite : 15;

        String sql =
                "SELECT p.id, p.nombre, p.descripcion, p.precio, p.stock, p.categoria_id, " +
                        "       COALESCE(c.nombre, 'Sin Categoría') AS categoria_nombre " +
                        "FROM productos p " +
                        "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                        "WHERE p.stock < ? " +
                        "ORDER BY p.stock ASC, p.nombre ASC";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, umbral);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ProductoDTO dto = new ProductoDTO();
                    dto.setId(rs.getInt("id"));
                    dto.setNombre(rs.getString("nombre"));
                    dto.setDescripcion(rs.getString("descripcion"));
                    dto.setPrecio(rs.getBigDecimal("precio"));
                    dto.setStock(rs.getInt("stock"));
                    dto.setCategoriaId(rs.getInt("categoria_id"));
                    dto.setCategoriaNombre(rs.getString("categoria_nombre"));
                    lista.add(dto);
                }
            }
        } catch (Exception e) {
            System.err.println("Error al obtener productos con stock bajo: " + e.getMessage());
            e.printStackTrace();
        }

        return lista;
    }

    public List<CategoriaReporteDTO> obtenerDesglosePorCategoria() {
        List<CategoriaReporteDTO> lista = new ArrayList<>();

        String sql =
                "SELECT c.id AS categoria_id, c.nombre AS categoria_nombre, " +
                        "       COUNT(p.id) AS cantidad_productos, " +
                        "       COALESCE(SUM(p.stock), 0) AS total_unidades, " +
                        "       COALESCE(SUM(p.precio * p.stock), 0) AS valor_total " +
                        "FROM categorias c " +
                        "LEFT JOIN productos p ON p.categoria_id = c.id " +
                        "GROUP BY c.id, c.nombre " +
                        "ORDER BY valor_total DESC, c.nombre ASC";

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                CategoriaReporteDTO dto = new CategoriaReporteDTO();
                dto.setCategoriaId(rs.getInt("categoria_id"));
                dto.setCategoriaNombre(rs.getString("categoria_nombre"));
                dto.setCantidadProductos(rs.getLong("cantidad_productos"));
                dto.setTotalUnidades(rs.getLong("total_unidades"));
                dto.setValorTotal(rs.getDouble("valor_total"));
                lista.add(dto);
            }
        } catch (Exception e) {
            System.err.println("Error al obtener desglose por categoría: " + e.getMessage());
            e.printStackTrace();
        }

        return lista;
    }

    public List<ReporteCompraDTO> obtenerReporteCompras(int umbralReposicion, String filtroCategoria) {
        List<ReporteCompraDTO> resultado = new ArrayList<>();
        int umbral = (umbralReposicion > 0) ? umbralReposicion : 15;
        int stockObjetivo = umbral * 2;

        StringBuilder sql = new StringBuilder(
                "SELECT p.id, p.nombre, COALESCE(c.nombre, 'Sin Categoría') AS categoria, p.stock, p.precio " +
                        "FROM productos p " +
                        "LEFT JOIN categorias c ON p.categoria_id = c.id " +
                        "WHERE p.stock < ? "
        );

        boolean tieneCategoria = filtroCategoria != null
                && !filtroCategoria.trim().isEmpty()
                && !"TODAS".equalsIgnoreCase(filtroCategoria.trim());

        if (tieneCategoria) {
            sql.append("AND LOWER(COALESCE(c.nombre, 'Sin Categoría')) LIKE LOWER(?) ");
        }
        sql.append("ORDER BY p.stock ASC, p.nombre ASC");

        try (Connection conn = abrirConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            ps.setInt(1, umbral);
            if (tieneCategoria) {
                ps.setString(2, "%" + filtroCategoria.trim() + "%");
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String nombre = rs.getString("nombre");
                    String categoria = rs.getString("categoria");
                    int stock = rs.getInt("stock");
                    BigDecimal precio = rs.getBigDecimal("precio");
                    int sugerida = Math.max(1, stockObjetivo - stock);

                    resultado.add(new ReporteCompraDTO(id, nombre, categoria, stock, sugerida, precio));
                }
            }
        } catch (Exception e) {
            System.err.println("Error al generar reporte de compras: " + e.getMessage());
            e.printStackTrace();
        }

        return resultado;
    }
}

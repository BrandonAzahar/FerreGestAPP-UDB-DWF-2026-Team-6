package com.ferregest.dto;

import java.io.Serializable;

/**
 * DTO auxiliar para el desglose analítico de inventario por categoría.
 * Utilizado tanto por el resumen ejecutivo de métricas como por la API REST y JSF.
 */
public class CategoriaReporteDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer categoriaId;
    private String categoriaNombre;
    private long cantidadProductos;
    private double valorTotal;

    public CategoriaReporteDTO() {
        this.categoriaNombre = "Sin Categoría";
    }

    public CategoriaReporteDTO(String categoriaNombre, long cantidadProductos, double valorTotal) {
        this(null, categoriaNombre, cantidadProductos, valorTotal);
    }

    public CategoriaReporteDTO(Integer categoriaId, String categoriaNombre, long cantidadProductos, double valorTotal) {
        this.categoriaId = categoriaId;
        this.categoriaNombre = (categoriaNombre != null && !categoriaNombre.trim().isEmpty()) 
                ? categoriaNombre 
                : "Sin Categoría";
        this.cantidadProductos = cantidadProductos;
        this.valorTotal = valorTotal;
    }

    public Integer getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Integer categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getCategoriaNombre() {
        return categoriaNombre;
    }

    public void setCategoriaNombre(String categoriaNombre) {
        this.categoriaNombre = (categoriaNombre != null && !categoriaNombre.trim().isEmpty())
                ? categoriaNombre
                : "Sin Categoría";
    }

    /**
     * Alias de conveniencia para plantillas y componentes JSF.
     */
    public String getNombreCategoria() {
        return categoriaNombre;
    }

    public void setNombreCategoria(String nombreCategoria) {
        setCategoriaNombre(nombreCategoria);
    }

    public long getCantidadProductos() {
        return cantidadProductos;
    }

    public void setCantidadProductos(long cantidadProductos) {
        this.cantidadProductos = cantidadProductos;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    /**
     * Formato monetario legible para reportes en vistas JSF.
     */
    public String getValorTotalFormateado() {
        return String.format(java.util.Locale.US, "$%,.2f", valorTotal);
    }

    @Override
    public String toString() {
        return "CategoriaReporteDTO{" +
                "categoriaId=" + categoriaId +
                ", categoriaNombre='" + categoriaNombre + '\'' +
                ", cantidadProductos=" + cantidadProductos +
                ", valorTotal=" + valorTotal +
                '}';
    }

    public void setTotalUnidades(long totalUnidades) {

    }
}

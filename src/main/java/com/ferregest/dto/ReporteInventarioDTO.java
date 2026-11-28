package com.ferregest.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Transfer Object (DTO) para consolidar las métricas de negocio
 * y el reporte global del inventario en FerreGest (Fase 4 - DWF).
 */
public class ReporteInventarioDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    // Métricas clave
    private long totalProductos;
    private long totalCategorias;
    private double valorTotalInventario;
    private long totalStockUnidades;
    private long totalStockBajo;

    // Listas detalladas
    private List<ProductoDTO> productosStockBajo;
    private List<CategoriaReporteDTO> desgloseCategorias;

    public ReporteInventarioDTO() {
        this.productosStockBajo = new ArrayList<>();
        this.desgloseCategorias = new ArrayList<>();
    }

    public ReporteInventarioDTO(long totalProductos, long totalCategorias, double valorTotalInventario,
                                long totalStockUnidades, long totalStockBajo,
                                List<ProductoDTO> productosStockBajo,
                                List<CategoriaReporteDTO> desgloseCategorias) {
        this.totalProductos = totalProductos;
        this.totalCategorias = totalCategorias;
        this.valorTotalInventario = valorTotalInventario;
        this.totalStockUnidades = totalStockUnidades;
        this.totalStockBajo = totalStockBajo;
        this.productosStockBajo = (productosStockBajo != null) ? productosStockBajo : new ArrayList<>();
        this.desgloseCategorias = (desgloseCategorias != null) ? desgloseCategorias : new ArrayList<>();
    }

    public long getTotalProductos() {
        return totalProductos;
    }

    public void setTotalProductos(long totalProductos) {
        this.totalProductos = totalProductos;
    }

    public long getTotalCategorias() {
        return totalCategorias;
    }

    public void setTotalCategorias(long totalCategorias) {
        this.totalCategorias = totalCategorias;
    }

    public double getValorTotalInventario() {
        return valorTotalInventario;
    }

    public void setValorTotalInventario(double valorTotalInventario) {
        this.valorTotalInventario = valorTotalInventario;
    }

    public long getTotalStockUnidades() {
        return totalStockUnidades;
    }

    public void setTotalStockUnidades(long totalStockUnidades) {
        this.totalStockUnidades = totalStockUnidades;
    }

    public long getTotalStockBajo() {
        return totalStockBajo;
    }

    public void setTotalStockBajo(long totalStockBajo) {
        this.totalStockBajo = totalStockBajo;
    }

    public List<ProductoDTO> getProductosStockBajo() {
        return productosStockBajo;
    }

    public void setProductosStockBajo(List<ProductoDTO> productosStockBajo) {
        this.productosStockBajo = productosStockBajo;
    }

    public List<CategoriaReporteDTO> getDesgloseCategorias() {
        return desgloseCategorias;
    }

    public void setDesgloseCategorias(List<CategoriaReporteDTO> desgloseCategorias) {
        this.desgloseCategorias = desgloseCategorias;
    }

    /**
     * Retorna el valor total del inventario formateado en moneda estadounidense ($).
     */
    public String getValorTotalInventarioFormateado() {
        return String.format(java.util.Locale.US, "$%,.2f", valorTotalInventario);
    }

    @Override
    public String toString() {
        return "ReporteInventarioDTO{" +
                "totalProductos=" + totalProductos +
                ", totalCategorias=" + totalCategorias +
                ", valorTotalInventario=" + valorTotalInventario +
                ", totalStockUnidades=" + totalStockUnidades +
                ", totalStockBajo=" + totalStockBajo +
                ", productosStockBajo=" + (productosStockBajo != null ? productosStockBajo.size() : 0) +
                ", desgloseCategorias=" + (desgloseCategorias != null ? desgloseCategorias.size() : 0) +
                '}';
    }
}

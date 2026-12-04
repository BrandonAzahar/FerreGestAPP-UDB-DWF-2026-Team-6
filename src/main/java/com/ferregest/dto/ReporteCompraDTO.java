package com.ferregest.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class ReporteCompraDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int productoId;
    private String producto;
    private String categoria;
    private int stockActual;
    private int cantidadSugerida;
    private BigDecimal precioUnitario;
    private BigDecimal costoEstimado;
    private String prioridad;

    public ReporteCompraDTO() {
    }

    public ReporteCompraDTO(int productoId, String producto, String categoria,
                            int stockActual, int cantidadSugerida, BigDecimal precioUnitario) {
        this.productoId = productoId;
        this.producto = producto;
        this.categoria = categoria;
        this.stockActual = stockActual;
        this.cantidadSugerida = Math.max(0, cantidadSugerida);
        this.precioUnitario = (precioUnitario != null) ? precioUnitario : BigDecimal.ZERO;
        this.costoEstimado = this.precioUnitario
                .multiply(BigDecimal.valueOf(this.cantidadSugerida))
                .setScale(2, RoundingMode.HALF_UP);
        if (stockActual <= 0) {
            this.prioridad = "URGENTE";
        } else if (stockActual <= 5) {
            this.prioridad = "ALTA";
        } else {
            this.prioridad = "MEDIA";
        }
    }

    public int getProductoId() {
        return productoId;
    }

    public void setProductoId(int productoId) {
        this.productoId = productoId;
    }

    public String getProducto() {
        return producto;
    }

    public void setProducto(String producto) {
        this.producto = producto;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getStockActual() {
        return stockActual;
    }

    public void setStockActual(int stockActual) {
        this.stockActual = stockActual;
    }

    public int getCantidadSugerida() {
        return cantidadSugerida;
    }

    public void setCantidadSugerida(int cantidadSugerida) {
        this.cantidadSugerida = cantidadSugerida;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getCostoEstimado() {
        return costoEstimado;
    }

    public void setCostoEstimado(BigDecimal costoEstimado) {
        this.costoEstimado = costoEstimado;
    }

    public String getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(String prioridad) {
        this.prioridad = prioridad;
    }

    public String getCostoEstimadoFormateado() {
        BigDecimal valor = (costoEstimado != null) ? costoEstimado : BigDecimal.ZERO;
        return "$" + String.format("%,.2f", valor);
    }
}

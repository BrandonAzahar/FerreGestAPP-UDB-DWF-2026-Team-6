package com.ferregest.bean;

import com.ferregest.dao.ReporteDAO;
import com.ferregest.dto.CategoriaReporteDTO;
import com.ferregest.dto.ProductoDTO;
import com.ferregest.dto.ReporteInventarioDTO;

import javax.annotation.PostConstruct;
import javax.faces.application.FacesMessage;
import javax.faces.context.FacesContext;
import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Managed Bean de JSF y CDI para la visualización y analítica del módulo de Reportes.
 * Expone métricas clave, productos con stock bajo y desglose por categorías.
 * Alcance @ViewScoped para integración reactiva con peticiones AJAX.
 */
@Named("reporteBean")
@ViewScoped
public class ReporteBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private ReporteDAO reporteDAO;
    private ReporteInventarioDTO reporte;
    private int limiteStockBajo = 15;

    private List<ProductoDTO> productosStockBajo;
    private List<CategoriaReporteDTO> desgloseCategorias;

    /**
     * Inicializa el DAO y carga los datos de analítica de inventario al crear la vista.
     */
    @PostConstruct
    public void init() {
        this.reporteDAO = new ReporteDAO();
        this.productosStockBajo = new ArrayList<>();
        this.desgloseCategorias = new ArrayList<>();
        recargar();
    }

    /**
     * Refresca las métricas de negocio y listas detalladas desde la base de datos vía JPA.
     */
    public void recargar() {
        try {
            this.reporte = reporteDAO.obtenerResumenInventario();
            if (this.reporte != null) {
                this.productosStockBajo = this.reporte.getProductosStockBajo();
                this.desgloseCategorias = this.reporte.getDesgloseCategorias();
            } else {
                this.reporte = new ReporteInventarioDTO();
                this.productosStockBajo = new ArrayList<>();
                this.desgloseCategorias = new ArrayList<>();
            }
        } catch (Exception e) {
            System.err.println("Error al recargar reporte de inventario: " + e.getMessage());
            e.printStackTrace();
            this.reporte = new ReporteInventarioDTO();
            this.productosStockBajo = new ArrayList<>();
            this.desgloseCategorias = new ArrayList<>();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar el reporte: " + e.getMessage());
        }
    }

    /**
     * Filtra los productos con stock bajo según el límite configurable por el usuario.
     */
    public void filtrarStockBajo() {
        try {
            if (limiteStockBajo <= 0) {
                limiteStockBajo = 15;
            }
            this.productosStockBajo = reporteDAO.obtenerProductosStockBajo(limiteStockBajo);
            if (this.reporte != null) {
                this.reporte.setTotalStockBajo(this.productosStockBajo.size());
                this.reporte.setProductosStockBajo(this.productosStockBajo);
            }
            addMessage(FacesMessage.SEVERITY_INFO, "Filtro Aplicado", 
                    "Mostrando productos con stock menor a " + limiteStockBajo + " unidades.");
        } catch (Exception e) {
            System.err.println("Error al filtrar productos por stock bajo: " + e.getMessage());
            e.printStackTrace();
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "Fallo al filtrar productos: " + e.getMessage());
        }
    }

    // Getters y Setters

    public ReporteInventarioDTO getReporte() {
        return reporte;
    }

    public void setReporte(ReporteInventarioDTO reporte) {
        this.reporte = reporte;
    }

    public long getTotalProductos() {
        return (reporte != null) ? reporte.getTotalProductos() : 0L;
    }

    public long getTotalCategorias() {
        return (reporte != null) ? reporte.getTotalCategorias() : 0L;
    }

    public double getValorTotalInventario() {
        return (reporte != null) ? reporte.getValorTotalInventario() : 0.0;
    }

    public long getTotalStockUnidades() {
        return (reporte != null) ? reporte.getTotalStockUnidades() : 0L;
    }

    public long getTotalStockBajo() {
        return (reporte != null) ? reporte.getTotalStockBajo() : 0L;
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

    public int getLimiteStockBajo() {
        return limiteStockBajo;
    }

    public void setLimiteStockBajo(int limiteStockBajo) {
        this.limiteStockBajo = limiteStockBajo;
    }

    public String getValorTotalInventarioFormateado() {
        return (reporte != null) 
                ? reporte.getValorTotalInventarioFormateado() 
                : "$0.00";
    }

    /**
     * Utilidad para encolar mensajes informativos o de error en el contexto JSF.
     */
    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, summary, detail));
        }
    }
}

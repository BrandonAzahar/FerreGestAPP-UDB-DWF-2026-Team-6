package com.ferregest.bean;

import com.ferregest.dao.ReporteDAO;
import com.ferregest.dto.CategoriaReporteDTO;
import com.ferregest.dto.ProductoDTO;
import com.ferregest.dto.ReporteCompraDTO;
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
 * Expone métricas clave, productos con stock bajo, desglose por categorías
 * y el reporte de compras/reposición.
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

    private List<ReporteCompraDTO> reporteCompras;
    private int umbralCompra = 15;
    private String filtroCategoriaCompra = "";
    private double totalEstimadoCompras;

    @PostConstruct
    public void init() {
        this.reporteDAO = new ReporteDAO();
        this.productosStockBajo = new ArrayList<>();
        this.desgloseCategorias = new ArrayList<>();
        this.reporteCompras = new ArrayList<>();
        recargar();
    }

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
            cargarReporteCompras();
        } catch (Exception e) {
            System.err.println("Error al recargar reporte de inventario: " + e.getMessage());
            e.printStackTrace();
            this.reporte = new ReporteInventarioDTO();
            this.productosStockBajo = new ArrayList<>();
            this.desgloseCategorias = new ArrayList<>();
            this.reporteCompras = new ArrayList<>();
            this.totalEstimadoCompras = 0.0;
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo actualizar el reporte: " + e.getMessage());
        }
    }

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

    public void cargarReporteCompras() {
        try {
            if (umbralCompra <= 0) {
                umbralCompra = 15;
            }
            this.reporteCompras = reporteDAO.obtenerReporteCompras(umbralCompra, filtroCategoriaCompra);
            if (this.reporteCompras == null) {
                this.reporteCompras = new ArrayList<>();
            }
            double suma = 0.0;
            for (ReporteCompraDTO item : this.reporteCompras) {
                if (item.getCostoEstimado() != null) {
                    suma += item.getCostoEstimado().doubleValue();
                }
            }
            this.totalEstimadoCompras = suma;
        } catch (Exception e) {
            System.err.println("Error al cargar reporte de compras: " + e.getMessage());
            e.printStackTrace();
            this.reporteCompras = new ArrayList<>();
            this.totalEstimadoCompras = 0.0;
            addMessage(FacesMessage.SEVERITY_ERROR, "Error", "No se pudo cargar el reporte de compras: " + e.getMessage());
        }
    }

    public void filtrarReporteCompras() {
        cargarReporteCompras();
        addMessage(FacesMessage.SEVERITY_INFO, "Reporte de Compras",
                "Mostrando sugerencias de compra para stock menor a " + umbralCompra + " unidades.");
    }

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

    public List<ReporteCompraDTO> getReporteCompras() {
        return reporteCompras;
    }

    public void setReporteCompras(List<ReporteCompraDTO> reporteCompras) {
        this.reporteCompras = reporteCompras;
    }

    public int getUmbralCompra() {
        return umbralCompra;
    }

    public void setUmbralCompra(int umbralCompra) {
        this.umbralCompra = umbralCompra;
    }

    public String getFiltroCategoriaCompra() {
        return filtroCategoriaCompra;
    }

    public void setFiltroCategoriaCompra(String filtroCategoriaCompra) {
        this.filtroCategoriaCompra = filtroCategoriaCompra;
    }

    public double getTotalEstimadoCompras() {
        return totalEstimadoCompras;
    }

    public String getTotalEstimadoComprasFormateado() {
        return "$" + String.format("%,.2f", totalEstimadoCompras);
    }

    private void addMessage(FacesMessage.Severity severity, String summary, String detail) {
        FacesContext context = FacesContext.getCurrentInstance();
        if (context != null) {
            context.addMessage(null, new FacesMessage(severity, summary, detail));
        }
    }
}

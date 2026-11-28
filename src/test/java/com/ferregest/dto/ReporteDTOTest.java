package com.ferregest.dto;

import com.ferregest.bean.ReporteBean;
import com.ferregest.rest.ReporteResource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Módulo de Reportes y Analítica (Fase 4)")
public class ReporteDTOTest {

    @Test
    @DisplayName("Debe instanciar CategoriaReporteDTO y formatear moneda correctamente")
    void testCategoriaReporteDTO() {
        CategoriaReporteDTO dto = new CategoriaReporteDTO(1, "Herramientas Eléctricas", 42L, 5420.50);

        assertEquals(1, dto.getCategoriaId());
        assertEquals("Herramientas Eléctricas", dto.getCategoriaNombre());
        assertEquals("Herramientas Eléctricas", dto.getNombreCategoria());
        assertEquals(42L, dto.getCantidadProductos());
        assertEquals(5420.50, dto.getValorTotal(), 0.001);
        assertEquals("$5,420.50", dto.getValorTotalFormateado());

        // Test constructor con valores por defecto
        CategoriaReporteDTO dtoVacio = new CategoriaReporteDTO();
        assertEquals("Sin Categoría", dtoVacio.getCategoriaNombre());
        assertEquals(0L, dtoVacio.getCantidadProductos());
        assertEquals(0.0, dtoVacio.getValorTotal(), 0.001);
    }

    @Test
    @DisplayName("Debe instanciar ReporteInventarioDTO con métricas consolidadas")
    void testReporteInventarioDTO() {
        List<ProductoDTO> stockBajo = new ArrayList<>();
        stockBajo.add(new ProductoDTO(1, "Martillo", "Martillo de acero", 12.50, 4, 2, "Herramientas"));
        stockBajo.add(new ProductoDTO(2, "Clavos 2in", "Caja 100u", 3.75, 10, 3, "Fijaciones"));

        List<CategoriaReporteDTO> desglose = new ArrayList<>();
        desglose.add(new CategoriaReporteDTO(2, "Herramientas", 15L, 1250.0));
        desglose.add(new CategoriaReporteDTO(3, "Fijaciones", 20L, 890.50));

        ReporteInventarioDTO reporte = new ReporteInventarioDTO(
                35L,
                2L,
                2140.50,
                180L,
                2L,
                stockBajo,
                desglose
        );

        assertEquals(35L, reporte.getTotalProductos());
        assertEquals(2L, reporte.getTotalCategorias());
        assertEquals(2140.50, reporte.getValorTotalInventario(), 0.001);
        assertEquals(180L, reporte.getTotalStockUnidades());
        assertEquals(2L, reporte.getTotalStockBajo());
        assertEquals(2, reporte.getProductosStockBajo().size());
        assertEquals(2, reporte.getDesgloseCategorias().size());
        assertEquals("$2,140.50", reporte.getValorTotalInventarioFormateado());
    }

    @Test
    @DisplayName("Debe validar propiedades y estado inicial de ReporteBean")
    void testReporteBean() {
        ReporteBean bean = new ReporteBean();
        assertNotNull(bean);
        assertEquals(15, bean.getLimiteStockBajo());

        bean.setLimiteStockBajo(20);
        assertEquals(20, bean.getLimiteStockBajo());

        // Verificación con DTO asignado
        ReporteInventarioDTO dto = new ReporteInventarioDTO();
        dto.setTotalProductos(50);
        dto.setTotalCategorias(5);
        dto.setValorTotalInventario(15000.75);
        dto.setTotalStockUnidades(320);
        dto.setTotalStockBajo(4);

        bean.setReporte(dto);
        assertEquals(50, bean.getTotalProductos());
        assertEquals(5, bean.getTotalCategorias());
        assertEquals(15000.75, bean.getValorTotalInventario(), 0.001);
        assertEquals(320, bean.getTotalStockUnidades());
        assertEquals(4, bean.getTotalStockBajo());
        assertEquals("$15,000.75", bean.getValorTotalInventarioFormateado());
    }

    @Test
    @DisplayName("Debe instanciar ReporteResource correctamente")
    void testReporteResource() {
        ReporteResource resource = new ReporteResource();
        assertNotNull(resource);
    }
}

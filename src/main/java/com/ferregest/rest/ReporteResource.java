package com.ferregest.rest;

import com.ferregest.dao.ReporteDAO;
import com.ferregest.dto.CategoriaReporteDTO;
import com.ferregest.dto.ProductoDTO;
import com.ferregest.dto.ReporteInventarioDTO;

import javax.ws.rs.Consumes;
import javax.ws.rs.DefaultValue;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Endpoint REST para Reportes de Inventario y Métricas Analíticas de FerreGest (Fase 4).
 * Provee servicios JSON para cuadros de mando (dashboards) y aplicaciones cliente externas.
 */
@Path("/reportes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReporteResource {

    private final ReporteDAO reporteDAO = new ReporteDAO();

    /**
     * GET /api/reportes/resumen
     * Retorna el reporte consolidado de inventario con todas las métricas de negocio,
     * productos en stock bajo y desglose por categorías.
     *
     * @return Response 200 (OK) con ReporteInventarioDTO o 500 (Internal Server Error)
     */
    @GET
    @Path("/resumen")
    public Response obtenerResumen() {
        try {
            ReporteInventarioDTO resumen = reporteDAO.obtenerResumenInventario();
            return Response.status(Response.Status.OK).entity(resumen).build();
        } catch (Exception e) {
            return crearRespuestaError(Response.Status.INTERNAL_SERVER_ERROR,
                    "Error interno del servidor al obtener el resumen de inventario: " + e.getMessage());
        }
    }

    /**
     * GET /api/reportes/stock-bajo?limite=15
     * Retorna la lista de productos cuyo stock está por debajo del umbral indicado,
     * ordenados ascendentemente para alertas de reabastecimiento.
     *
     * @param limite Umbral de stock crítico (opcional, valor por defecto: 15)
     * @return Response 200 (OK) con List<ProductoDTO> o 500 (Internal Server Error)
     */
    @GET
    @Path("/stock-bajo")
    public Response obtenerStockBajo(@QueryParam("limite") @DefaultValue("15") int limite) {
        try {
            int lim = (limite > 0) ? limite : 15;
            List<ProductoDTO> productos = reporteDAO.obtenerProductosStockBajo(lim);
            return Response.status(Response.Status.OK).entity(productos).build();
        } catch (Exception e) {
            return crearRespuestaError(Response.Status.INTERNAL_SERVER_ERROR,
                    "Error interno del servidor al consultar productos con stock bajo: " + e.getMessage());
        }
    }

    /**
     * GET /api/reportes/desglose-categorias
     * Retorna el desglose analítico de productos y valorización económica por cada categoría.
     *
     * @return Response 200 (OK) con List<CategoriaReporteDTO> o 500 (Internal Server Error)
     */
    @GET
    @Path("/desglose-categorias")
    public Response obtenerDesgloseCategorias() {
        try {
            List<CategoriaReporteDTO> desglose = reporteDAO.obtenerDesglosePorCategoria();
            return Response.status(Response.Status.OK).entity(desglose).build();
        } catch (Exception e) {
            return crearRespuestaError(Response.Status.INTERNAL_SERVER_ERROR,
                    "Error interno del servidor al consultar desglose por categorías: " + e.getMessage());
        }
    }

    /**
     * Construye una respuesta de error uniforme en formato JSON.
     */
    private Response crearRespuestaError(Response.Status status, String mensaje) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", status.getStatusCode());
        error.put("error", status.getReasonPhrase());
        error.put("mensaje", mensaje);
        return Response.status(status).entity(error).build();
    }
}
